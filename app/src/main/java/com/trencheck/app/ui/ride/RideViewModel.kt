package com.trencheck.app.ui.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.FareMatrixEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.FareCalculator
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

sealed interface RouteFlowStep {
    data class BoardOrigin(
        val station: StationEntity,
    ) : RouteFlowStep

    data class IntermediateStop(
        val station: StationEntity,
        val stopNumber: Int,
        val isPreExitAlertStop: Boolean,
    ) : RouteFlowStep

    data class LineTransfer(
        val fromStation: StationEntity,
        val toStation: StationEntity,
        val landmark: String,
    ) : RouteFlowStep

    data class ArriveDestination(
        val station: StationEntity,
        val totalStops: Int,
    ) : RouteFlowStep
}

data class UndoableTripLog(
    val tripLogId: Long,
    val beepCardId: Long?,
    val deductedCentavos: Long,
)

data class RideSnackbarMessage(
    val id: Long = System.nanoTime(),
    val message: String,
    val actionLabel: String? = null,
    val showHistoryAction: Boolean = false,
    val undoPayload: UndoableTripLog? = null,
)

data class RideUiState(
    val preferences: UserTransitPreferences = UserTransitPreferences(),
    val activeBeepCard: BeepCardEntity? = null,
    val selectedLineCode: String = "LRT-1",
    val stations: List<StationEntity> = emptyList(),
    val originStationId: String? = null,
    val destinationStationId: String? = null,
    val resolvedFare: ResolvedTripFare? = null,
    val routeFlowSteps: List<RouteFlowStep> = emptyList(),
    val recentTrips: List<TripLogEntity> = emptyList(),
    val stopAlertState: StopAlertState = StopAlertState(),
    val needsLocationPermissionPrompt: Boolean = false,
    val snackbar: RideSnackbarMessage? = null,
) {
    val snackbarMessage: String?
        get() = snackbar?.message

    val originLineStations: List<StationEntity>
        get() = stations
            .filter { it.lineCode == selectedLineCode }
            .sortedBy { it.sequence }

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

    private val selectedLine = MutableStateFlow("LRT-1")
    private val selectedOriginId = MutableStateFlow<String?>(null)
    private val selectedDestinationId = MutableStateFlow<String?>(null)
    private val initializedDefaults = MutableStateFlow(false)

    // In-memory indexes for synchronous < 1ms fare resolution (Doherty Threshold)
    private var stationsById: Map<String, StationEntity> = emptyMap()
    private var stationsByLine: Map<String, List<StationEntity>> = emptyMap()
    private var faresByPair: Map<Pair<String, String>, FareMatrixEntity> = emptyMap()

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
            transitRepository.observeRecentTrips(limit = 50).collect { trips ->
                _uiState.update { it.copy(recentTrips = trips) }
            }
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                activeCardFlow,
                transitRepository.observeAllStations(),
                transitRepository.observeAllFares(),
                stopAlertController.state,
            ) { prefs, card, stations, fares, alertState ->
                RideStreamSnapshot(prefs, card, stations, fares, alertState)
            }.collect { (prefs, card, stations, fares, alertState) ->
                stationsById = stations.associateBy { it.id }
                stationsByLine = stations
                    .groupBy { it.lineCode }
                    .mapValues { (_, list) -> list.sortedBy { it.sequence } }
                faresByPair = fares.associateBy { it.originStationId to it.destinationStationId }

                if (!initializedDefaults.value && stations.isNotEmpty()) {
                    val defaultOrigin = prefs.homeStationId?.takeIf { id -> stationsById.containsKey(id) }
                        ?: stations.firstOrNull { it.id == "LRT1-FPJ" }?.id
                        ?: stations.first().id
                    val originStation = stationsById.getValue(defaultOrigin)
                    val defaultDest = defaultDestinationForLine(
                        lineCode = originStation.lineCode,
                        originId = defaultOrigin,
                    )

                    selectedLine.value = originStation.lineCode
                    selectedOriginId.value = defaultOrigin
                    selectedDestinationId.value = defaultDest
                    initializedDefaults.value = true
                }

                val originId = selectedOriginId.value
                val destId = selectedDestinationId.value
                val resolved = resolveSyncOrFallback(
                    originId = originId,
                    destId = destId,
                    ticketMode = prefs.defaultTicketMode,
                    commuterType = prefs.commuterType,
                )
                val flowSteps = buildRouteFlowSteps(resolved)

                _uiState.update { state ->
                    state.copy(
                        preferences = prefs,
                        activeBeepCard = card,
                        selectedLineCode = selectedLine.value,
                        stations = stations,
                        originStationId = originId,
                        destinationStationId = destId,
                        resolvedFare = resolved,
                        routeFlowSteps = flowSteps,
                        stopAlertState = alertState,
                    )
                }
            }
        }
    }

    /**
     * Switches the starting train line pill (LRT-1 | LRT-2 | MRT-3), updating FROM to a
     * valid origin on that line and resetting TO to a valid default destination on that same line.
     */
    fun onSelectLine(lineCode: String) {
        if (selectedLine.value == lineCode &&
            stationsById[selectedOriginId.value]?.lineCode == lineCode &&
            stationsById[selectedDestinationId.value]?.lineCode == lineCode
        ) {
            return
        }
        selectedLine.value = lineCode

        val lineStations = stationsByLine[lineCode].orEmpty()
        if (lineStations.isNotEmpty()) {
            val homeId = _uiState.value.preferences.homeStationId
            val nextOrigin = homeId?.takeIf { id -> lineStations.any { it.id == id } }
                ?: lineStations.first().id
            val nextDest = defaultDestinationForLine(lineCode = lineCode, originId = nextOrigin)

            selectedOriginId.value = nextOrigin
            selectedDestinationId.value = nextDest
        }

        recalculateFareImmediately()
    }

    fun onToggleTicketMode(mode: TicketMode) {
        val current = _uiState.value
        val nextPrefs = current.preferences.copy(defaultTicketMode = mode)
        val resolved = resolveFareSync(
            originId = selectedOriginId.value,
            destId = selectedDestinationId.value,
            ticketMode = mode,
            commuterType = nextPrefs.commuterType,
        )
        _uiState.update { it.copy(preferences = nextPrefs, resolvedFare = resolved ?: it.resolvedFare) }
        viewModelScope.launch {
            preferencesRepository.updateDefaultTicketMode(mode)
        }
    }

    fun onSelectCommuterType(type: CommuterType) {
        val current = _uiState.value
        val nextPrefs = current.preferences.copy(commuterType = type)
        val resolved = resolveFareSync(
            originId = selectedOriginId.value,
            destId = selectedDestinationId.value,
            ticketMode = nextPrefs.defaultTicketMode,
            commuterType = type,
        )
        _uiState.update { it.copy(preferences = nextPrefs, resolvedFare = resolved ?: it.resolvedFare) }
        viewModelScope.launch {
            preferencesRepository.updateCommuterType(type)
        }
    }

    fun onToggleCommuterType() {
        val next = when (_uiState.value.preferences.commuterType) {
            CommuterType.REGULAR -> CommuterType.DISCOUNTED
            CommuterType.DISCOUNTED -> CommuterType.REGULAR
        }
        onSelectCommuterType(next)
    }

    fun onSelectOrigin(station: StationEntity) {
        selectedLine.value = station.lineCode
        selectedOriginId.value = station.id
        if (selectedDestinationId.value == station.id) {
            selectedDestinationId.value = defaultDestinationForLine(
                lineCode = station.lineCode,
                originId = station.id,
            )
        }
        recalculateFareImmediately()
    }

    fun onSelectDestination(station: StationEntity) {
        val previousDestId = selectedDestinationId.value
        selectedDestinationId.value = station.id
        // Same-station guard: automatically swap or pick a distinct origin so invalid ₱0.00 states cannot occur
        if (selectedOriginId.value == station.id) {
            val replacementOrigin = previousDestId
                ?.takeIf { it != station.id && stationsById.containsKey(it) }
                ?: defaultDestinationForLine(
                    lineCode = station.lineCode,
                    originId = station.id,
                )
            if (replacementOrigin != null) {
                selectedOriginId.value = replacementOrigin
                stationsById[replacementOrigin]?.lineCode?.let { nextLine ->
                    selectedLine.value = nextLine
                }
            }
        }
        recalculateFareImmediately()
    }

    fun onSwapStations() {
        val currentOrigin = selectedOriginId.value
        val currentDest = selectedDestinationId.value
        selectedOriginId.value = currentDest
        selectedDestinationId.value = currentOrigin
        stationsById[currentDest]?.lineCode?.let { nextLine ->
            selectedLine.value = nextLine
        }
        recalculateFareImmediately()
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
            val originLabel = shortStationLabel(resolved.origin)
            val destLabel = shortStationLabel(resolved.destination)

            when (mode) {
                TicketMode.BEEP_CARD -> {
                    val card = state.activeBeepCard
                    if (card == null) {
                        showSnackbar("Add a Beep card above or switch to SJT mode.")
                        return@launch
                    }
                    val previousBalance = card.balanceCentavos
                    val updatedCard = beepCardRepository.deductFare(card.id, resolved.finalFareCentavos)
                    val actualDeducted = (previousBalance - (updatedCard?.balanceCentavos ?: 0L))
                        .coerceAtLeast(0L)
                    val tripLogId = transitRepository.logTrip(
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
                    showSnackbar(
                        message = "Trip logged · $fareFormatted",
                        actionLabel = "Undo",
                        showHistoryAction = true,
                        undoPayload = UndoableTripLog(
                            tripLogId = tripLogId,
                            beepCardId = card.id,
                            deductedCentavos = actualDeducted,
                        ),
                    )
                }

                TicketMode.SJT -> {
                    val tripLogId = transitRepository.logTrip(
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
                    showSnackbar(
                        message = "Trip logged · $fareFormatted",
                        actionLabel = "Undo",
                        showHistoryAction = true,
                        undoPayload = UndoableTripLog(
                            tripLogId = tripLogId,
                            beepCardId = null,
                            deductedCentavos = 0L,
                        ),
                    )
                }
            }
        }
    }

    fun onUndoLoggedTrip(payload: UndoableTripLog) {
        viewModelScope.launch {
            transitRepository.deleteTripById(payload.tripLogId)
            val cardId = payload.beepCardId
            if (cardId != null && payload.deductedCentavos > 0L) {
                val restored = beepCardRepository.reloadBalance(cardId, payload.deductedCentavos)
                val balText = restored?.formattedBalance()?.let { " · Balance: $it" }.orEmpty()
                showSnackbar("Trip undone (+${BeepCardEntity.formatPesoFromCentavos(payload.deductedCentavos)})$balText")
            } else {
                showSnackbar("Trip log undone.")
            }
        }
    }

    fun onLoadTripFromHistory(trip: TripLogEntity) {
        val origin = stationsById[trip.originStationId] ?: return
        val destination = stationsById[trip.destinationStationId] ?: return
        if (origin.id == destination.id) return
        selectedLine.value = origin.lineCode
        selectedOriginId.value = origin.id
        selectedDestinationId.value = destination.id
        initializedDefaults.value = true
        recalculateFareImmediately()
        showSnackbar("Route loaded")
    }

    /**
     * One-tap handoff from the Fares geographic rail map: loads the exact selected Origin
     * (and Destination, if chosen) onto the Ride tab and optionally aligns TicketMode.
     */
    fun onLoadRouteFromMap(
        originStationId: String,
        destinationStationId: String? = null,
        ticketMode: TicketMode? = null,
    ) {
        val origin = stationsById[originStationId] ?: return
        val validDest = destinationStationId
            ?.takeIf { it != origin.id && stationsById.containsKey(it) }
            ?: defaultDestinationForLine(lineCode = origin.lineCode, originId = origin.id)

        selectedLine.value = origin.lineCode
        selectedOriginId.value = origin.id
        selectedDestinationId.value = validDest
        initializedDefaults.value = true

        if (ticketMode != null && ticketMode != _uiState.value.preferences.defaultTicketMode) {
            onToggleTicketMode(ticketMode)
        }
        recalculateFareImmediately()
    }

    fun onDeleteTrip(tripId: Long) {
        viewModelScope.launch {
            transitRepository.deleteTripById(tripId)
        }
    }

    fun onClearAllTrips() {
        viewModelScope.launch {
            transitRepository.clearAllTrips()
            showSnackbar("Trip history cleared")
        }
    }

    fun onStartStopAlertClicked() {
        val resolved = _uiState.value.resolvedFare ?: return
        val trigger = resolved.alertTriggerStation ?: return

        if (!stopAlertController.hasLocationPermission()) {
            _uiState.update { it.copy(needsLocationPermissionPrompt = true) }
            return
        }

        if (!stopAlertController.isLocationProviderEnabled()) {
            _uiState.update { it.copy(needsLocationPermissionPrompt = false) }
            showSnackbar("Turn on device Location (GPS) to start a stop alert.")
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
            _uiState.update { it.copy(needsLocationPermissionPrompt = false) }
            showSnackbar("Unable to start stop alert. Check location permission and GPS.")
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
        _uiState.update { it.copy(snackbar = null) }
    }

    private fun defaultDestinationForLine(lineCode: String, originId: String): String? {
        val lineStations = stationsByLine[lineCode].orEmpty()
        return lineStations.lastOrNull { it.id != originId }?.id
            ?: lineStations.firstOrNull { it.id != originId }?.id
    }

    private fun resolveFareSync(
        originId: String?,
        destId: String?,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? {
        if (originId == null || destId == null) return null
        if (stationsById.isEmpty() || faresByPair.isEmpty()) return null
        return FareCalculator.resolveFareInMemory(
            stationsById = stationsById,
            stationsByLine = stationsByLine,
            faresByPair = faresByPair,
            originStationId = originId,
            destinationStationId = destId,
            ticketMode = ticketMode,
            commuterType = commuterType,
        )
    }

    private suspend fun resolveSyncOrFallback(
        originId: String?,
        destId: String?,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? {
        if (originId == null || destId == null) return null
        return resolveFareSync(originId, destId, ticketMode, commuterType)
            ?: transitRepository.resolveFare(
                originStationId = originId,
                destinationStationId = destId,
                ticketMode = ticketMode,
                commuterType = commuterType,
            )
    }

    private fun recalculateFareImmediately() {
        val lineCode = selectedLine.value
        val originId = selectedOriginId.value
        val destId = selectedDestinationId.value
        val prefs = _uiState.value.preferences

        val syncResolved = resolveFareSync(
            originId = originId,
            destId = destId,
            ticketMode = prefs.defaultTicketMode,
            commuterType = prefs.commuterType,
        )
        if (syncResolved != null) {
            val flowSteps = buildRouteFlowSteps(syncResolved)
            _uiState.update {
                it.copy(
                    selectedLineCode = lineCode,
                    originStationId = originId,
                    destinationStationId = destId,
                    resolvedFare = syncResolved,
                    routeFlowSteps = flowSteps,
                )
            }
            return
        }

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
            val flowSteps = buildRouteFlowSteps(resolved)
            _uiState.update {
                it.copy(
                    selectedLineCode = lineCode,
                    originStationId = originId,
                    destinationStationId = destId,
                    resolvedFare = resolved,
                    routeFlowSteps = flowSteps,
                )
            }
        }
    }

    private fun buildRouteFlowSteps(resolved: ResolvedTripFare?): List<RouteFlowStep> {
        if (resolved == null || resolved.origin.id == resolved.destination.id) return emptyList()
        val transfer = resolved.transferBreakdown

        if (transfer == null) {
            val lineStations = stationsByLine[resolved.origin.lineCode].orEmpty()
            val path = orderedStationSlice(lineStations, resolved.origin, resolved.destination)
            if (path.size < 2) return emptyList()

            return buildList {
                add(RouteFlowStep.BoardOrigin(path.first()))
                for (i in 1 until path.lastIndex) {
                    add(
                        RouteFlowStep.IntermediateStop(
                            station = path[i],
                            stopNumber = i,
                            isPreExitAlertStop = i == path.lastIndex - 1,
                        ),
                    )
                }
                add(
                    RouteFlowStep.ArriveDestination(
                        station = path.last(),
                        totalStops = resolved.stopCount,
                    ),
                )
            }
        }

        // Cross-line 2-leg journey: Leg 1 stations -> Transfer walkway -> Leg 2 stations
        val leg1Line = stationsByLine[transfer.leg1Origin.lineCode].orEmpty()
        val leg2Line = stationsByLine[transfer.leg2Destination.lineCode].orEmpty()
        val leg1Path = orderedStationSlice(leg1Line, transfer.leg1Origin, transfer.leg1TransferExit)
        val leg2Path = orderedStationSlice(leg2Line, transfer.leg2TransferEntry, transfer.leg2Destination)
        if (leg1Path.isEmpty() || leg2Path.isEmpty()) return emptyList()

        return buildList {
            var stopCounter = 0
            add(RouteFlowStep.BoardOrigin(leg1Path.first()))

            // Remaining Leg 1 stops up to and including the Leg 1 transfer exit station
            for (i in 1 until leg1Path.size) {
                stopCounter++
                val isPreExit = leg2Path.size == 1 && i == leg1Path.lastIndex
                add(
                    RouteFlowStep.IntermediateStop(
                        station = leg1Path[i],
                        stopNumber = stopCounter,
                        isPreExitAlertStop = isPreExit,
                    ),
                )
            }

            // Cross-line walkway connector
            add(
                RouteFlowStep.LineTransfer(
                    fromStation = transfer.leg1TransferExit,
                    toStation = transfer.leg2TransferEntry,
                    landmark = transfer.walkwayLandmark,
                ),
            )

            if (leg2Path.size == 1) {
                // Destination is the Leg 2 transfer station itself
                add(
                    RouteFlowStep.ArriveDestination(
                        station = leg2Path.first(),
                        totalStops = resolved.stopCount,
                    ),
                )
            } else {
                // Leg 2 entry station + intermediate stops up to destination
                for (i in 0 until leg2Path.lastIndex) {
                    if (i > 0) stopCounter++
                    add(
                        RouteFlowStep.IntermediateStop(
                            station = leg2Path[i],
                            stopNumber = stopCounter,
                            isPreExitAlertStop = i == leg2Path.lastIndex - 1,
                        ),
                    )
                }
                add(
                    RouteFlowStep.ArriveDestination(
                        station = leg2Path.last(),
                        totalStops = resolved.stopCount,
                    ),
                )
            }
        }
    }

    private fun orderedStationSlice(
        lineStations: List<StationEntity>,
        start: StationEntity,
        end: StationEntity,
    ): List<StationEntity> {
        if (start.id == end.id) return listOf(start)
        val ordered = lineStations.sortedBy { it.sequence }
        val startIdx = ordered.indexOfFirst { it.id == start.id }
        val endIdx = ordered.indexOfFirst { it.id == end.id }
        if (startIdx == -1 || endIdx == -1) return listOf(start, end)
        return if (startIdx <= endIdx) {
            ordered.subList(startIdx, endIdx + 1)
        } else {
            ordered.subList(endIdx, startIdx + 1).reversed()
        }
    }

    private fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        showHistoryAction: Boolean = false,
        undoPayload: UndoableTripLog? = null,
    ) {
        _uiState.update {
            it.copy(
                snackbar = RideSnackbarMessage(
                    message = message,
                    actionLabel = actionLabel,
                    showHistoryAction = showHistoryAction,
                    undoPayload = undoPayload,
                ),
            )
        }
    }

    private fun shortStationLabel(station: StationEntity): String {
        return if (station.name.length <= 12) station.name else station.code
    }

    private data class RideStreamSnapshot(
        val preferences: UserTransitPreferences,
        val activeCard: BeepCardEntity?,
        val stations: List<StationEntity>,
        val fares: List<FareMatrixEntity>,
        val alertState: StopAlertState,
    )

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
