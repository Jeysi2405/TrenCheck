package com.trencheck.app.ui.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import com.trencheck.app.domain.geofence.StopAlertController
import com.trencheck.app.domain.geofence.StopAlertState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RideUiState(
    val preferences: UserTransitPreferences = UserTransitPreferences(),
    val activeBeepCard: BeepCardEntity? = null,
    val stations: List<StationEntity> = emptyList(),
    val originStationId: String? = null,
    val destinationStationId: String? = null,
    val resolvedFare: ResolvedTripFare? = null,
    val stopAlertState: StopAlertState = StopAlertState(),
    val needsLocationPermissionPrompt: Boolean = false,
    val snackbarMessage: String? = null,
) {
    val originStation: StationEntity?
        get() = stations.firstOrNull { it.id == originStationId }

    val destinationStation: StationEntity?
        get() = stations.firstOrNull { it.id == destinationStationId }

    val canLogTrip: Boolean
        get() {
            val fare = resolvedFare ?: return false
            if (fare.origin.id == fare.destination.id) return false
            return when (preferences.defaultTicketMode) {
                TicketMode.SJT -> true
                TicketMode.BEEP_CARD -> activeBeepCard != null
            }
        }

    val canStartStopAlert: Boolean
        get() {
            val fare = resolvedFare ?: return false
            return fare.origin.id != fare.destination.id && fare.alertTriggerStation != null
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RideViewModel(
    private val preferencesRepository: UserTransitPreferencesRepository,
    private val beepCardRepository: BeepCardRepository,
    private val transitRepository: TransitRepository,
    private val stopAlertController: StopAlertController,
) : ViewModel() {

    private val selectedOriginId = MutableStateFlow<String?>(null)
    private val selectedDestinationId = MutableStateFlow<String?>(null)
    private val initializedDefaults = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(RideUiState())
    val uiState: StateFlow<RideUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        val activeCardFlow = preferencesRepository.preferences.flatMapLatest { prefs ->
            val id = prefs.activeBeepCardId
            if (id != null) {
                beepCardRepository.observeCardById(id)
            } else {
                flowOf(null)
            }
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                activeCardFlow,
                transitRepository.observeAllStations(),
                stopAlertController.state,
            ) { prefs, card, stations, alertState ->
                Quad(prefs, card, stations, alertState)
            }.collect { (prefs, card, stations, alertState) ->
                if (!initializedDefaults.value && stations.isNotEmpty()) {
                    val defaultOrigin = prefs.homeStationId?.takeIf { id -> stations.any { it.id == id } }
                        ?: stations.firstOrNull { it.id == "LRT1-FPJ" }?.id
                        ?: stations.first().id
                    val originStation = stations.first { it.id == defaultOrigin }
                    val defaultDest = stations
                        .filter { it.lineCode == originStation.lineCode && it.id != originStation.id }
                        .lastOrNull()?.id
                        ?: stations.firstOrNull { it.id != defaultOrigin }?.id

                    selectedOriginId.value = defaultOrigin
                    selectedDestinationId.value = defaultDest
                    initializedDefaults.value = true
                }

                val originId = selectedOriginId.value
                val destId = selectedDestinationId.value
                val resolved = if (originId != null && destId != null) {
                    transitRepository.resolveFare(
                        originStationId = originId,
                        destinationStationId = destId,
                        ticketMode = prefs.defaultTicketMode,
                        commuterType = prefs.commuterType,
                    )
                } else {
                    null
                }

                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        activeBeepCard = card,
                        stations = stations,
                        originStationId = originId,
                        destinationStationId = destId,
                        resolvedFare = resolved,
                        stopAlertState = alertState,
                    )
                }
            }
        }
    }

    fun onToggleTicketMode(mode: TicketMode) {
        viewModelScope.launch {
            preferencesRepository.updateDefaultTicketMode(mode)
        }
    }

    fun onSelectCommuterType(type: CommuterType) {
        viewModelScope.launch {
            preferencesRepository.updateCommuterType(type)
        }
    }

    fun onSelectOrigin(station: StationEntity) {
        selectedOriginId.value = station.id
        recalculateFare()
    }

    fun onSelectDestination(station: StationEntity) {
        selectedDestinationId.value = station.id
        recalculateFare()
    }

    fun onSwapStations() {
        val currentOrigin = selectedOriginId.value
        val currentDest = selectedDestinationId.value
        selectedOriginId.value = currentDest
        selectedDestinationId.value = currentOrigin
        recalculateFare()
    }

    fun onQuickReloadBalance(deltaCentavos: Long) {
        val card = _uiState.value.activeBeepCard ?: return
        viewModelScope.launch {
            val updated = beepCardRepository.reloadBalance(card.id, deltaCentavos)
            if (updated != null) {
                showSnackbar("Added ${BeepCardEntity.formatPesoFromCentavos(deltaCentavos)}. New balance: ${updated.formattedBalance()}")
            }
        }
    }

    fun onSetExactBalance(newBalanceCentavos: Long) {
        val card = _uiState.value.activeBeepCard ?: return
        viewModelScope.launch {
            val updated = beepCardRepository.adjustBalance(card.id, newBalanceCentavos)
            if (updated != null) {
                showSnackbar("Balance synced to ${updated.formattedBalance()}")
            }
        }
    }

    fun onAddQuickBeepCard(label: String, balanceCentavos: Long) {
        viewModelScope.launch {
            val id = beepCardRepository.addCard(
                BeepCardEntity(
                    label = label.trim().ifEmpty { "Main Beep" },
                    balanceCentavos = balanceCentavos,
                ),
            )
            preferencesRepository.updateActiveBeepCardId(id)
            showSnackbar("Beep card added (${BeepCardEntity.formatPesoFromCentavos(balanceCentavos)})")
        }
    }

    fun onLogTrip() {
        val state = _uiState.value
        val resolved = state.resolvedFare ?: return
        if (resolved.origin.id == resolved.destination.id) return

        viewModelScope.launch {
            val mode = state.preferences.defaultTicketMode
            val fareFormatted = BeepCardEntity.formatPesoFromCentavos(resolved.finalFareCentavos)

            when (mode) {
                TicketMode.BEEP_CARD -> {
                    val card = state.activeBeepCard
                    if (card == null) {
                        showSnackbar("Add a Beep card first or switch to SJT mode.")
                        return@launch
                    }
                    val updatedCard = beepCardRepository.deductFare(card.id, resolved.finalFareCentavos)
                    transitRepository.logTrip(
                        TripLogEntity(
                            originStationId = resolved.origin.id,
                            originStationName = resolved.origin.name,
                            destinationStationId = resolved.destination.id,
                            destinationStationName = resolved.destination.name,
                            lineSummary = resolved.lineSummary,
                            ticketMode = TicketMode.BEEP_CARD.name,
                            commuterType = state.preferences.commuterType.name,
                            fareCentavos = resolved.finalFareCentavos,
                            beepCardId = card.id,
                            beepCardLabel = card.label,
                        ),
                    )
                    val remaining = updatedCard?.formattedBalance() ?: "₱0.00"
                    showSnackbar("Logged ${resolved.origin.code} → ${resolved.destination.code}. Deducted $fareFormatted. Balance: $remaining")
                }

                TicketMode.SJT -> {
                    transitRepository.logTrip(
                        TripLogEntity(
                            originStationId = resolved.origin.id,
                            originStationName = resolved.origin.name,
                            destinationStationId = resolved.destination.id,
                            destinationStationName = resolved.destination.name,
                            lineSummary = resolved.lineSummary,
                            ticketMode = TicketMode.SJT.name,
                            commuterType = state.preferences.commuterType.name,
                            fareCentavos = resolved.finalFareCentavos,
                        ),
                    )
                    showSnackbar("Logged SJT trip ${resolved.origin.code} → ${resolved.destination.code} ($fareFormatted)")
                }
            }
        }
    }

    fun onStartStopAlertClicked() {
        val resolved = _uiState.value.resolvedFare ?: return
        val trigger = resolved.alertTriggerStation ?: return

        if (!stopAlertController.hasLocationPermission()) {
            _uiState.update { it.copy(needsLocationPermissionPrompt = true) }
            return
        }

        val started = stopAlertController.startAlert(
            origin = resolved.origin,
            destination = resolved.destination,
            triggerStation = trigger,
        )
        if (started) {
            _uiState.update { it.copy(needsLocationPermissionPrompt = false) }
            showSnackbar("Stop alert set: vibrates at ${trigger.name}.")
        } else {
            _uiState.update { it.copy(needsLocationPermissionPrompt = true) }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            _uiState.update { it.copy(needsLocationPermissionPrompt = false) }
            onStartStopAlertClicked()
        } else {
            _uiState.update { it.copy(needsLocationPermissionPrompt = true) }
            showSnackbar("Location permission required for proximity stop alert.")
        }
    }

    fun onDismissLocationPrompt() {
        _uiState.update { it.copy(needsLocationPermissionPrompt = false) }
    }

    fun onCancelStopAlert() {
        stopAlertController.cancelAlert()
        showSnackbar("Stop alert cancelled.")
    }

    fun onSnackbarDismissed() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun recalculateFare() {
        val originId = selectedOriginId.value
        val destId = selectedDestinationId.value
        val prefs = _uiState.value.preferences
        viewModelScope.launch {
            val resolved = if (originId != null && destId != null) {
                transitRepository.resolveFare(
                    originStationId = originId,
                    destinationStationId = destId,
                    ticketMode = prefs.defaultTicketMode,
                    commuterType = prefs.commuterType,
                )
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    originStationId = originId,
                    destinationStationId = destId,
                    resolvedFare = resolved,
                )
            }
        }
    }

    private fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    class Factory(
        private val preferencesRepository: UserTransitPreferencesRepository,
        private val beepCardRepository: BeepCardRepository,
        private val transitRepository: TransitRepository,
        private val stopAlertController: StopAlertController,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RideViewModel::class.java))
            return RideViewModel(
                preferencesRepository = preferencesRepository,
                beepCardRepository = beepCardRepository,
                transitRepository = transitRepository,
                stopAlertController = stopAlertController,
            ) as T
        }
    }
}
