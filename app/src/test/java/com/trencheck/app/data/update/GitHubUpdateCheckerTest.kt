package com.trencheck.app.data.update

import android.content.Intent
import com.trencheck.app.data.local.FareMatrixEntity
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.ui.cards.CardsViewModel
import com.trencheck.app.ui.onboarding.FakeBeepCardRepository
import com.trencheck.app.ui.onboarding.FakeUserTransitPreferencesRepository
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GitHubUpdateCheckerTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tagExtraction_parsesValidReleaseRedirectUrls() {
        assertEquals(
            "v1.2",
            GitHubUpdateChecker.extractTagFromReleaseUrl(
                "https://github.com/Jeysi2405/TrenCheck/releases/tag/v1.2",
            ),
        )
        assertEquals(
            "2.0.1",
            GitHubUpdateChecker.extractTagFromReleaseUrl(
                "https://github.com/Jeysi2405/TrenCheck/releases/tag/2.0.1?ref=latest",
            ),
        )
        assertNull(
            GitHubUpdateChecker.extractTagFromReleaseUrl(
                "https://github.com/Jeysi2405/TrenCheck/releases",
            ),
        )
    }

    @Test
    fun semanticVersionComparison_handlesMultiDigitAndPrefixVariants() {
        assertEquals("1.3", GitHubUpdateChecker.normalizeVersion("TrenCheck-v1.3"))
        assertEquals("1.3", GitHubUpdateChecker.normalizeVersion("TrenCheck-1.3"))
        assertEquals("1.3.1", GitHubUpdateChecker.normalizeVersion("TrenCheck-v1.3.1-beta"))
        assertEquals("1.3", GitHubUpdateChecker.normalizeVersion("v1.3"))
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("TrenCheck-v1.3", "1.2") > 0)
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("TrenCheck-1.3", "v1.2") > 0)
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("v1.2", "1.1") > 0)
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("1.10", "1.2") > 0)
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("1.1.1", "1.1") > 0)
        assertEquals(0, GitHubUpdateChecker.compareSemanticVersions("TrenCheck-v1.3", "1.3.0"))
        assertEquals(0, GitHubUpdateChecker.compareSemanticVersions("v1.1", "1.1.0"))
        assertTrue(GitHubUpdateChecker.compareSemanticVersions("1.0", "1.1") < 0)
    }

    @Test
    fun expandedAssetsParser_extractsApkFilenameUrlAndSize() {
        val sampleHtml = """
            <li>
              <a href="/Jeysi2405/TrenCheck/releases/download/v1.2/TrenCheck-v1.2.apk">
                <span>TrenCheck-v1.2.apk</span>
              </a>
              <span class="color-fg-muted">2.45 MB</span>
            </li>
        """.trimIndent()

        val parsed = GitHubUpdateChecker.parseApkAssetFromExpandedHtml(
            html = sampleHtml,
            owner = "Jeysi2405",
            repo = "TrenCheck",
            tagName = "v1.2",
        )
        assertNotNull(parsed)
        assertEquals("TrenCheck-v1.2.apk", parsed?.fileName)
        assertEquals(
            "https://github.com/Jeysi2405/TrenCheck/releases/download/v1.2/TrenCheck-v1.2.apk",
            parsed?.downloadUrl,
        )
        assertNotNull(parsed?.sizeBytes)
        assertTrue((parsed?.sizeBytes ?: 0L) > 2_500_000L)
    }

    @Test
    fun releaseNotesExtractor_stripsHtmlAndPreservesBullets() {
        val html = """
            <div class="markdown-body my-3">
              <h2>TrenCheck v1.2</h2>
              <ul>
                <li>Added in-app update checker</li>
                <li>Faster LRT-1 &amp; MRT-3 lookup</li>
              </ul>
            </div>
        """.trimIndent()

        val notes = GitHubUpdateChecker.extractReleaseNotes(html)
        assertNotNull(notes)
        assertTrue(notes!!.contains("TrenCheck v1.2"))
        assertTrue(notes.contains("• Added in-app update checker"))
        assertTrue(notes.contains("LRT-1 & MRT-3"))
    }

    @Test
    fun cardsViewModel_updateCheckFlow_handlesUpToDateAvailableAndOffline() = runTest {
        val fakeChecker = FakeUpdateChecker()
        val fakeDownloader = FakeUpdateDownloader()
        val vm = CardsViewModel(
            preferencesRepository = FakeUserTransitPreferencesRepository(),
            beepCardRepository = FakeBeepCardRepository(),
            transitRepository = EmptyTransitRepository(),
            updateChecker = fakeChecker,
            updateDownloader = fakeDownloader,
            installedVersionName = "1.1",
        )
        advanceUntilIdle()

        // 1. Offline error
        fakeChecker.nextResult = UpdateCheckResult.Error(GitHubUpdateChecker.OFFLINE_MESSAGE)
        vm.onCheckForUpdate()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.updateState.showUpdatePrompt)
        assertEquals(GitHubUpdateChecker.OFFLINE_MESSAGE, vm.uiState.value.updateState.statusMessage)

        // 2. Up to date
        fakeChecker.nextResult = UpdateCheckResult.UpToDate("1.1", "1.1")
        vm.onCheckForUpdate()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.updateState.showUpdatePrompt)
        assertEquals("Up to date (v1.1)", vm.uiState.value.updateState.statusMessage)

        // 3. Newer release available -> auto-opens prompt
        val release = ReleaseInfo(
            tagName = "v1.2",
            versionName = "1.2",
            downloadUrl = "https://github.com/Jeysi2405/TrenCheck/releases/download/v1.2/TrenCheck-v1.2.apk",
            assetFileName = "TrenCheck-v1.2.apk",
            fileSizeBytes = 2_100_000L,
            releaseNotes = "• Faster fare table",
        )
        fakeChecker.nextResult = UpdateCheckResult.UpdateAvailable("1.1", release)
        vm.onCheckForUpdate()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.updateState.showUpdatePrompt)
        assertEquals("1.2", vm.uiState.value.updateState.availableRelease?.versionName)

        // 4. Start & cancel download cleanly
        vm.onStartApkDownload()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.updateState.downloadState is ApkDownloadState.Ready)

        vm.onCancelApkDownload()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.updateState.downloadState is ApkDownloadState.Cancelled)
    }

    @Test
    fun cardsViewModel_addEditDeleteUndoAndSettingsSync() = runTest {
        val prefsRepo = FakeUserTransitPreferencesRepository()
        val cardRepo = FakeBeepCardRepository()
        val vm = CardsViewModel(
            preferencesRepository = prefsRepo,
            beepCardRepository = cardRepo,
            transitRepository = EmptyTransitRepository(),
            updateChecker = FakeUpdateChecker(),
            updateDownloader = FakeUpdateDownloader(),
            installedVersionName = "1.9",
        )
        advanceUntilIdle()

        // Add card -> auto-activates first card
        vm.onAddCard(label = "Daily Beep", balanceCentavos = 10_000L, lowBalanceThresholdCentavos = 2_000L)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.cards.size)
        val created = vm.uiState.value.cards.first()
        assertEquals(created.id, vm.uiState.value.preferences.activeBeepCardId)

        // Edit label, balance, and threshold
        vm.onUpdateCardDetails(
            card = created,
            newLabel = "Work Beep",
            newThresholdCentavos = 3_000L,
            newBalanceCentavos = 25_000L,
        )
        advanceUntilIdle()
        val edited = vm.uiState.value.cards.first()
        assertEquals("Work Beep", edited.label)
        assertEquals(25_000L, edited.balanceCentavos)
        assertEquals(3_000L, edited.lowBalanceThresholdCentavos)

        // Delete card -> emits Undo snackbar, and Undo restores card & active status
        vm.onDeleteCard(edited.id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.cards.isEmpty())
        assertNull(vm.uiState.value.preferences.activeBeepCardId)
        val undo = vm.uiState.value.snackbar?.undoDeletedCard
        assertNotNull(undo)
        assertEquals("Undo", vm.uiState.value.snackbar?.actionLabel)

        vm.onUndoDeleteCard(undo!!)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.cards.size)
        assertEquals("Work Beep", vm.uiState.value.cards.first().label)
        assertNotNull(vm.uiState.value.preferences.activeBeepCardId)

        // Global preferences sync & Home Station clear
        vm.onSelectCommuterType(CommuterType.DISCOUNTED)
        vm.onSelectDefaultTicketMode(TicketMode.SJT)
        vm.onSelectHomeStation(null)
        advanceUntilIdle()
        assertEquals(CommuterType.DISCOUNTED, prefsRepo.current.commuterType)
        assertEquals(TicketMode.SJT, prefsRepo.current.defaultTicketMode)
        assertNull(prefsRepo.current.homeStationId)
    }
}

private class FakeUpdateChecker : UpdateChecker {
    var nextResult: UpdateCheckResult = UpdateCheckResult.UpToDate("1.1", "1.1")
    override suspend fun checkForUpdate(installedVersion: String): UpdateCheckResult = nextResult
}

private class FakeUpdateDownloader : UpdateDownloader {
    private val _state = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    override val downloadState: StateFlow<ApkDownloadState> = _state

    override suspend fun downloadApk(release: ReleaseInfo) {
        _state.value = ApkDownloadState.Ready(
            apkFile = File("TrenCheck-${release.versionName}.apk"),
            totalBytes = release.fileSizeBytes ?: 1_000_000L,
        )
    }

    override fun cancelDownload() {
        _state.value = ApkDownloadState.Cancelled
    }

    override fun resetState() {
        _state.value = ApkDownloadState.Idle
    }

    override fun canRequestPackageInstalls(): Boolean = true
    override fun buildUnknownSourcesSettingsIntent(): Intent = Intent()
    override fun buildInstallApkIntent(apkFile: File): Intent = Intent()
}

private class EmptyTransitRepository : TransitRepository {
    override suspend fun ensureSeeded() = Unit
    override fun observeAllStations(): Flow<List<StationEntity>> = flowOf(emptyList())
    override fun observeStationsByLine(lineCode: String): Flow<List<StationEntity>> = flowOf(emptyList())
    override fun observeFaresFromOrigin(lineCode: String, originStationId: String): Flow<List<FareMatrixEntity>> = flowOf(emptyList())
    override fun observeAllFares(): Flow<List<FareMatrixEntity>> = flowOf(emptyList())
    override fun observeAllGateGuides(): Flow<List<GateGuideEntity>> = flowOf(emptyList())
    override fun observeRecentTrips(limit: Int): Flow<List<TripLogEntity>> = flowOf(emptyList())
    override fun getInterchangeGuides(): List<InterchangeGuide> = emptyList()
    override suspend fun getAllStations(): List<StationEntity> = emptyList()
    override suspend fun resolveFare(
        originStationId: String,
        destinationStationId: String,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? = null
    override suspend fun logTrip(trip: TripLogEntity): Long = 1L
    override suspend fun deleteTripById(tripId: Long) = Unit
    override suspend fun clearAllTrips() = Unit
}
