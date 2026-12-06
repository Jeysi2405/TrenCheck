package com.trencheck.app.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState

    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val percentage: Int,
        val speedMBps: Double,
    ) : ApkDownloadState

    data class Ready(
        val apkFile: File,
        val totalBytes: Long,
    ) : ApkDownloadState

    data object Cancelled : ApkDownloadState

    data class Failed(
        val message: String,
    ) : ApkDownloadState
}

interface UpdateDownloader {
    val downloadState: StateFlow<ApkDownloadState>

    suspend fun downloadApk(release: ReleaseInfo)

    fun cancelDownload()

    fun resetState()

    fun canRequestPackageInstalls(): Boolean

    fun buildUnknownSourcesSettingsIntent(): Intent

    fun buildInstallApkIntent(apkFile: File): Intent
}

/**
 * High-speed streaming APK downloader and Android Package Installer launcher.
 * Uses HTTP/2, connection pooling, Accept-Encoding: identity (no proxy/GZIP stalls),
 * and a 64 KB streaming buffer writing into cacheDir/updates/.
 */
class ApkUpdateDownloader(
    private val context: Context,
    private val client: OkHttpClient = defaultDownloadClient(),
) : UpdateDownloader {

    private val appContext = context.applicationContext
    private val _downloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    override val downloadState: StateFlow<ApkDownloadState> = _downloadState.asStateFlow()

    @Volatile
    private var activeCall: Call? = null

    @Volatile
    private var cancelledByUser: Boolean = false

    override suspend fun downloadApk(release: ReleaseInfo) = withContext(Dispatchers.IO) {
        cancelledByUser = false
        val updatesDir = File(appContext.cacheDir, UPDATES_SUBDIR).apply { mkdirs() }
        val targetFile = File(updatesDir, "TrenCheck-${release.versionName}.apk")
        val tempFile = File(updatesDir, "TrenCheck-${release.versionName}.apk.part")

        // Reuse cached APK if already downloaded and non-empty matching expected size
        if (targetFile.exists() && targetFile.length() > 0L &&
            (release.fileSizeBytes == null || kotlin.math.abs(targetFile.length() - release.fileSizeBytes) < 16_384L)
        ) {
            _downloadState.value = ApkDownloadState.Ready(
                apkFile = targetFile,
                totalBytes = targetFile.length(),
            )
            return@withContext
        }

        // Clean up older cached APKs before downloading new release
        updatesDir.listFiles()?.forEach { existing ->
            if (existing.isFile) {
                existing.delete()
            }
        }

        _downloadState.value = ApkDownloadState.Downloading(
            bytesDownloaded = 0L,
            totalBytes = release.fileSizeBytes ?: -1L,
            percentage = 0,
            speedMBps = 0.0,
        )

        val request = Request.Builder()
            .url(release.downloadUrl)
            .header("User-Agent", USER_AGENT)
            .header("Accept-Encoding", "identity")
            .get()
            .build()

        val call = client.newCall(request)
        activeCall = call

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    tempFile.delete()
                    _downloadState.value = ApkDownloadState.Failed(
                        "Download failed (HTTP ${response.code}).",
                    )
                    return@withContext
                }

                val body = response.body ?: run {
                    tempFile.delete()
                    _downloadState.value = ApkDownloadState.Failed("Empty APK response.")
                    return@withContext
                }

                val contentLength = body.contentLength().takeIf { it > 0L }
                    ?: release.fileSizeBytes
                    ?: -1L

                val buffer = ByteArray(BUFFER_SIZE_BYTES)
                var downloaded = 0L
                val startTimeNanos = System.nanoTime()
                var lastEmitNanos = startTimeNanos

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        while (true) {
                            if (cancelledByUser) {
                                throw CancellationException("Download cancelled")
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val nowNanos = System.nanoTime()
                            if (nowNanos - lastEmitNanos >= PROGRESS_EMIT_INTERVAL_NANOS) {
                                lastEmitNanos = nowNanos
                                val elapsedSec = ((nowNanos - startTimeNanos) / 1_000_000_000.0)
                                    .coerceAtLeast(0.05)
                                val speedMBps = (downloaded / BYTES_PER_MB) / elapsedSec
                                val pct = if (contentLength > 0L) {
                                    ((downloaded * 100L) / contentLength).toInt().coerceIn(0, 99)
                                } else {
                                    0
                                }
                                _downloadState.value = ApkDownloadState.Downloading(
                                    bytesDownloaded = downloaded,
                                    totalBytes = contentLength,
                                    percentage = pct,
                                    speedMBps = speedMBps,
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (cancelledByUser) {
                    tempFile.delete()
                    _downloadState.value = ApkDownloadState.Cancelled
                    return@withContext
                }

                if (targetFile.exists()) targetFile.delete()
                val renamed = tempFile.renameTo(targetFile)
                if (!renamed) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                val finalSize = targetFile.length()
                _downloadState.value = ApkDownloadState.Ready(
                    apkFile = targetFile,
                    totalBytes = finalSize,
                )
            }
        } catch (e: CancellationException) {
            tempFile.delete()
            _downloadState.value = ApkDownloadState.Cancelled
        } catch (e: UnknownHostException) {
            tempFile.delete()
            _downloadState.value = if (cancelledByUser) {
                ApkDownloadState.Cancelled
            } else {
                ApkDownloadState.Failed(GitHubUpdateChecker.OFFLINE_MESSAGE)
            }
        } catch (e: SocketTimeoutException) {
            tempFile.delete()
            _downloadState.value = if (cancelledByUser) {
                ApkDownloadState.Cancelled
            } else {
                ApkDownloadState.Failed("Download timed out. Try again.")
            }
        } catch (e: IOException) {
            tempFile.delete()
            _downloadState.value = if (cancelledByUser) {
                ApkDownloadState.Cancelled
            } else {
                ApkDownloadState.Failed("Download interrupted. Try again.")
            }
        } finally {
            activeCall = null
        }
    }

    override fun cancelDownload() {
        cancelledByUser = true
        activeCall?.cancel()
        activeCall = null
        _downloadState.value = ApkDownloadState.Cancelled
    }

    override fun resetState() {
        activeCall?.cancel()
        activeCall = null
        cancelledByUser = false
        _downloadState.value = ApkDownloadState.Idle
    }

    override fun canRequestPackageInstalls(): Boolean {
        return appContext.packageManager.canRequestPackageInstalls()
    }

    override fun buildUnknownSourcesSettingsIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${appContext.packageName}"),
        )
    }

    override fun buildInstallApkIntent(apkFile: File): Intent {
        val contentUri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            apkFile,
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    companion object {
        private const val UPDATES_SUBDIR = "updates"
        private const val BUFFER_SIZE_BYTES = 65_536 // 64 KB
        private const val PROGRESS_EMIT_INTERVAL_NANOS = 100_000_000L // 100 ms
        private const val BYTES_PER_MB = 1_048_576.0
        private const val USER_AGENT = "TrenCheck-Android"
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

        fun defaultDownloadClient(): OkHttpClient = OkHttpClient.Builder()
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        fun formatBytesToMb(bytes: Long): String {
            val mb = bytes / BYTES_PER_MB
            return String.format(Locale.US, "%.1f MB", mb)
        }
    }
}
