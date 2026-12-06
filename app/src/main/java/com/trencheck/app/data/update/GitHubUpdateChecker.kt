package com.trencheck.app.data.update

import com.trencheck.app.BuildConfig
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val downloadUrl: String,
    val assetFileName: String,
    val fileSizeBytes: Long?,
    val releaseNotes: String?,
)

sealed interface UpdateCheckResult {
    data class UpToDate(
        val installedVersion: String,
        val latestVersion: String,
    ) : UpdateCheckResult

    data class UpdateAvailable(
        val installedVersion: String,
        val release: ReleaseInfo,
    ) : UpdateCheckResult

    data class Error(
        val message: String,
    ) : UpdateCheckResult
}

interface UpdateChecker {
    suspend fun checkForUpdate(
        installedVersion: String = BuildConfig.VERSION_NAME,
    ): UpdateCheckResult
}

/**
 * Rate-limit-free GitHub Releases update checker.
 * Resolves the latest tag from the HTTP redirect on /releases/latest and parses APK asset metadata
 * from /releases/expanded_assets/<tag> without calling the rate-limited api.github.com REST API.
 */
class GitHubUpdateChecker(
    private val owner: String = DEFAULT_OWNER,
    private val repo: String = DEFAULT_REPO,
    private val client: OkHttpClient = defaultClient(),
) : UpdateChecker {

    override suspend fun checkForUpdate(installedVersion: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            try {
                val latestUrl = "https://github.com/$owner/$repo/releases/latest"
                val latestRequest = Request.Builder()
                    .url(latestUrl)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "text/html,application/xhtml+xml")
                    .get()
                    .build()

                val (resolvedUrl, releaseHtml) = client.newCall(latestRequest).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext UpdateCheckResult.Error(
                            "Update check failed (HTTP ${response.code}).",
                        )
                    }
                    response.request.url.toString() to (response.body?.string().orEmpty())
                }

                val tagName = extractTagFromReleaseUrl(resolvedUrl)
                    ?: return@withContext UpdateCheckResult.Error(
                        "No release published yet.",
                    )

                val latestVersion = normalizeVersion(tagName)
                val normalizedInstalled = normalizeVersion(installedVersion)

                if (compareSemanticVersions(latestVersion, normalizedInstalled) <= 0) {
                    return@withContext UpdateCheckResult.UpToDate(
                        installedVersion = normalizedInstalled,
                        latestVersion = latestVersion,
                    )
                }

                val releaseNotes = extractReleaseNotes(releaseHtml)
                val assetMeta = fetchApkAssetMetadata(tagName)
                val assetFileName = assetMeta?.fileName ?: DEFAULT_APK_FILENAME
                val downloadUrl = assetMeta?.downloadUrl
                    ?: "https://github.com/$owner/$repo/releases/download/$tagName/$DEFAULT_APK_FILENAME"

                UpdateCheckResult.UpdateAvailable(
                    installedVersion = normalizedInstalled,
                    release = ReleaseInfo(
                        tagName = tagName,
                        versionName = latestVersion,
                        downloadUrl = downloadUrl,
                        assetFileName = assetFileName,
                        fileSizeBytes = assetMeta?.sizeBytes,
                        releaseNotes = releaseNotes,
                    ),
                )
            } catch (e: UnknownHostException) {
                UpdateCheckResult.Error(OFFLINE_MESSAGE)
            } catch (e: SocketTimeoutException) {
                UpdateCheckResult.Error(OFFLINE_MESSAGE)
            } catch (e: ConnectException) {
                UpdateCheckResult.Error(OFFLINE_MESSAGE)
            } catch (e: SSLException) {
                UpdateCheckResult.Error(OFFLINE_MESSAGE)
            } catch (e: IOException) {
                UpdateCheckResult.Error(OFFLINE_MESSAGE)
            }
        }

    private fun fetchApkAssetMetadata(tagName: String): ApkAssetMeta? {
        val expandedAssetsUrl = "https://github.com/$owner/$repo/releases/expanded_assets/$tagName"
        val request = Request.Builder()
            .url(expandedAssetsUrl)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html")
            .get()
            .build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val html = response.body?.string().orEmpty()
                parseApkAssetFromExpandedHtml(
                    html = html,
                    owner = owner,
                    repo = repo,
                    tagName = tagName,
                )
            }
        }.getOrNull()
    }

    internal data class ApkAssetMeta(
        val fileName: String,
        val downloadUrl: String,
        val sizeBytes: Long?,
    )

    companion object {
        const val DEFAULT_OWNER = "Jeysi2405"
        const val DEFAULT_REPO = "TrenCheck"
        const val DEFAULT_APK_FILENAME = "app-release.apk"
        const val OFFLINE_MESSAGE = "No internet connection. Try again when online."
        private const val USER_AGENT = "TrenCheck-Android"

        private val TAG_PATH_REGEX = Regex("""/releases/tag/([^/?#]+)""")
        private val SEMVER_REGEX = Regex("""(\d+(?:\.\d+)*)""")
        private val PREFIX_REGEX = Regex("""^(?i)trencheck[-_]?""")
        private val MARKDOWN_BODY_REGEX = Regex(
            pattern = """<div[^>]*class="[^"]*markdown-body[^"]*"[^>]*>(.*?)</div>""",
            options = setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
        )
        private val SIZE_LABEL_REGEX = Regex(
            pattern = """(\d+(?:\.\d+)?)\s*(B|KB|MB|GB)\b""",
            option = RegexOption.IGNORE_CASE,
        )

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        fun extractTagFromReleaseUrl(url: String): String? {
            val match = TAG_PATH_REGEX.find(url) ?: return null
            return match.groupValues.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
        }

        fun normalizeVersion(raw: String): String {
            val trimmed = raw.trim()
            val stripped = trimmed
                .replace(PREFIX_REGEX, "")
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
                .trim()
            return SEMVER_REGEX.find(stripped)?.groupValues?.getOrNull(1)
                ?: SEMVER_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
                ?: stripped
        }

        /**
         * Compares two semantic version strings (e.g. "1.10" > "1.2" > "1.1.1" > "1.1").
         * Returns > 0 if [latest] > [current], 0 if equal, < 0 if [latest] < [current].
         */
        fun compareSemanticVersions(latest: String, current: String): Int {
            val latestParts = normalizeVersion(latest)
                .split('.')
                .map { it.toIntOrNull() ?: 0 }
            val currentParts = normalizeVersion(current)
                .split('.')
                .map { it.toIntOrNull() ?: 0 }

            val maxLen = maxOf(latestParts.size, currentParts.size)
            for (index in 0 until maxLen) {
                val l = latestParts.getOrElse(index) { 0 }
                val c = currentParts.getOrElse(index) { 0 }
                if (l != c) return l.compareTo(c)
            }
            return 0
        }

        internal fun parseApkAssetFromExpandedHtml(
            html: String,
            owner: String,
            repo: String,
            tagName: String,
        ): ApkAssetMeta? {
            val escapedTag = Regex.escape(tagName)
            val hrefRegex = Regex(
                """href="(/$owner/$repo/releases/download/$escapedTag/([^"/?#]+\.apk))"""",
                RegexOption.IGNORE_CASE,
            )
            val matches = hrefRegex.findAll(html).toList()
            if (matches.isEmpty()) return null

            // Prefer app-release.apk if present, otherwise first .apk asset on that release tag
            val chosen = matches.firstOrNull {
                it.groupValues[2].equals(DEFAULT_APK_FILENAME, ignoreCase = true)
            } ?: matches.first()

            val relativeHref = chosen.groupValues[1]
            val fileName = chosen.groupValues[2]

            // Parse human-readable size near the matched asset entry (within ~600 chars after href)
            val windowEnd = (chosen.range.last + 600).coerceAtMost(html.length)
            val snippet = html.substring(chosen.range.first, windowEnd)
            val sizeBytes = parseHumanReadableSizeToBytes(snippet)

            return ApkAssetMeta(
                fileName = fileName,
                downloadUrl = "https://github.com$relativeHref",
                sizeBytes = sizeBytes,
            )
        }

        internal fun parseHumanReadableSizeToBytes(snippet: String): Long? {
            val match = SIZE_LABEL_REGEX.find(snippet) ?: return null
            val value = match.groupValues[1].toDoubleOrNull() ?: return null
            val unit = match.groupValues[2].uppercase(Locale.ROOT)
            val multiplier = when (unit) {
                "B" -> 1.0
                "KB" -> 1_024.0
                "MB" -> 1_024.0 * 1_024.0
                "GB" -> 1_024.0 * 1_024.0 * 1_024.0
                else -> return null
            }
            return (value * multiplier).roundToLong()
        }

        internal fun extractReleaseNotes(html: String): String? {
            val raw = MARKDOWN_BODY_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return null
            val plain = raw
                .replace(Regex("""<li[^>]*>""", RegexOption.IGNORE_CASE), "\n• ")
                .replace(Regex("""</(p|div|h1|h2|h3|h4|li|br)>""", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("""<[^>]+>"""), "")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&rarr;", "→")
                .replace("&harr;", "↔")
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n")
                .take(800)
                .trim()

            return plain.takeIf { it.isNotEmpty() }
        }
    }
}
