package com.trencheck.app.ui.cards

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.BuildConfig
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import com.trencheck.app.data.update.ApkDownloadState
import com.trencheck.app.data.update.ReleaseInfo
import com.trencheck.app.data.update.UpdateCheckResult
import com.trencheck.app.data.update.UpdateChecker
import com.trencheck.app.data.update.UpdateDownloader
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUpdateUiState(
    val installedVersion: String = BuildConfig.VERSION_NAME,
    val isChecking: Boolean = false,
    val statusMessage: String? = null,
    val availableRelease: ReleaseInfo? = null,
    val showUpdatePrompt: Boolean = false,
    val downloadState: ApkDownloadState = ApkDownloadState.Idle,
    val pendingInstallAfterPermission: Boolean = false,
)

data class CardsUiState(
    val preferences: UserTransitPreferences = UserTransitPreferences(),
    val cards: List<BeepCardEntity> = emptyList(),
    val stations: List<StationEntity> = emptyList(),
    val recentTrips: List<TripLogEntity> = emptyList(),
    val updateState: AppUpdateUiState = AppUpdateUiState(),
) {
    val homeStation: StationEntity?
        get() = stations.firstOrNull { it.id == preferences.homeStationId }
}

class CardsViewModel(
    private val preferencesRepository: UserTransitPreferencesRepository,
    private val beepCardRepository: BeepCardRepository,
    private val transitRepository: TransitRepository,
    private val updateChecker: UpdateChecker,
    private val updateDownloader: UpdateDownloader,
    private val installedVersionName: String = BuildConfig.VERSION_NAME,
) : ViewModel() {

    private val localUpdateState = MutableStateFlow(
        AppUpdateUiState(installedVersion = installedVersionName),
    )
    private var downloadJob: Job? = null

    private val _uiState = MutableStateFlow(
        CardsUiState(updateState = AppUpdateUiState(installedVersion = installedVersionName)),
    )
    val uiState: StateFlow<CardsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        val combinedUpdateFlow = combine(
            localUpdateState,
            updateDownloader.downloadState,
        ) { local, downloadState ->
            local.copy(downloadState = downloadState)
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                beepCardRepository.observeAllCards(),
                transitRepository.observeAllStations(),
                transitRepository.observeRecentTrips(limit = 40),
                combinedUpdateFlow,
            ) { prefs, cards, stations, trips, update ->
                CardsUiState(
                    preferences = prefs,
                    cards = cards,
                    stations = stations,
                    recentTrips = trips,
                    updateState = update,
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun onSelectCommuterType(type: CommuterType) {
        viewModelScope.launch {
            preferencesRepository.updateCommuterType(type)
        }
    }

    fun onSelectDefaultTicketMode(mode: TicketMode) {
        viewModelScope.launch {
            preferencesRepository.updateDefaultTicketMode(mode)
        }
    }

    fun onSelectHomeStation(station: StationEntity?) {
        viewModelScope.launch {
            preferencesRepository.updateHomeStationId(station?.id)
        }
    }

    fun onSelectActiveCard(cardId: Long) {
        viewModelScope.launch {
            preferencesRepository.updateActiveBeepCardId(cardId)
        }
    }

    fun onAddCard(
        label: String,
        balanceCentavos: Long,
        lowBalanceThresholdCentavos: Long,
        lastFourDigits: String?,
    ) {
        viewModelScope.launch {
            val newId = beepCardRepository.addCard(
                BeepCardEntity(
                    label = label.trim().ifEmpty { "Beep Card" },
                    balanceCentavos = balanceCentavos.coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS),
                    lowBalanceThresholdCentavos = lowBalanceThresholdCentavos.coerceAtLeast(0L),
                    lastFourDigits = lastFourDigits?.trim()?.takeIf { it.length == 4 },
                ),
            )
            if (_uiState.value.preferences.activeBeepCardId == null) {
                preferencesRepository.updateActiveBeepCardId(newId)
            }
        }
    }

    fun onUpdateCardDetails(
        card: BeepCardEntity,
        newLabel: String,
        newThresholdCentavos: Long,
        newLastFour: String?,
    ) {
        viewModelScope.launch {
            beepCardRepository.updateCard(
                card.copy(
                    label = newLabel.trim().ifEmpty { card.label },
                    lowBalanceThresholdCentavos = newThresholdCentavos.coerceAtLeast(0L),
                    lastFourDigits = newLastFour?.trim()?.takeIf { it.length == 4 },
                ),
            )
        }
    }

    fun onQuickReloadCard(cardId: Long, deltaCentavos: Long) {
        viewModelScope.launch {
            beepCardRepository.reloadBalance(cardId, deltaCentavos)
        }
    }

    fun onSetExactCardBalance(cardId: Long, newBalanceCentavos: Long) {
        viewModelScope.launch {
            beepCardRepository.adjustBalance(cardId, newBalanceCentavos)
        }
    }

    fun onDeleteCard(cardId: Long) {
        viewModelScope.launch {
            val wasActive = _uiState.value.preferences.activeBeepCardId == cardId
            beepCardRepository.deleteCard(cardId)
            if (wasActive) {
                val remaining = beepCardRepository.getAllCards()
                preferencesRepository.updateActiveBeepCardId(remaining.firstOrNull()?.id)
            }
        }
    }

    // --- In-App GitHub Update Flow ---

    fun onCheckForUpdate() {
        if (localUpdateState.value.isChecking) return
        viewModelScope.launch {
            localUpdateState.update {
                it.copy(
                    isChecking = true,
                    statusMessage = "Checking GitHub...",
                )
            }
            when (val result = updateChecker.checkForUpdate(installedVersionName)) {
                is UpdateCheckResult.UpToDate -> {
                    localUpdateState.update {
                        it.copy(
                            isChecking = false,
                            availableRelease = null,
                            showUpdatePrompt = false,
                            statusMessage = "Up to date (v${result.installedVersion})",
                        )
                    }
                }

                is UpdateCheckResult.UpdateAvailable -> {
                    updateDownloader.resetState()
                    localUpdateState.update {
                        it.copy(
                            isChecking = false,
                            availableRelease = result.release,
                            showUpdatePrompt = true,
                            statusMessage = "Update available: v${result.release.versionName}",
                            pendingInstallAfterPermission = false,
                        )
                    }
                }

                is UpdateCheckResult.Error -> {
                    localUpdateState.update {
                        it.copy(
                            isChecking = false,
                            statusMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onOpenAvailableUpdatePrompt() {
        if (localUpdateState.value.availableRelease != null) {
            localUpdateState.update { it.copy(showUpdatePrompt = true) }
        }
    }

    fun onDismissUpdatePrompt() {
        // Prevent dismissing while actively downloading without explicit Cancel
        if (_uiState.value.updateState.downloadState is ApkDownloadState.Downloading) return
        localUpdateState.update {
            it.copy(
                showUpdatePrompt = false,
                pendingInstallAfterPermission = false,
            )
        }
    }

    fun onStartApkDownload() {
        val release = localUpdateState.value.availableRelease ?: return
        if (_uiState.value.updateState.downloadState is ApkDownloadState.Downloading) return

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            updateDownloader.downloadApk(release)
        }
    }

    fun onCancelApkDownload() {
        updateDownloader.cancelDownload()
        downloadJob?.cancel()
        downloadJob = null
    }

    fun canRequestPackageInstalls(): Boolean = updateDownloader.canRequestPackageInstalls()

    fun buildUnknownSourcesSettingsIntent(): Intent =
        updateDownloader.buildUnknownSourcesSettingsIntent()

    fun buildInstallApkIntent(apkFile: File): Intent =
        updateDownloader.buildInstallApkIntent(apkFile)

    fun onMarkPendingInstallAfterPermission(pending: Boolean) {
        localUpdateState.update { it.copy(pendingInstallAfterPermission = pending) }
    }

    class Factory(
        private val preferencesRepository: UserTransitPreferencesRepository,
        private val beepCardRepository: BeepCardRepository,
        private val transitRepository: TransitRepository,
        private val updateChecker: UpdateChecker,
        private val updateDownloader: UpdateDownloader,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(CardsViewModel::class.java))
            return CardsViewModel(
                preferencesRepository = preferencesRepository,
                beepCardRepository = beepCardRepository,
                transitRepository = transitRepository,
                updateChecker = updateChecker,
                updateDownloader = updateDownloader,
            ) as T
        }
    }
}
