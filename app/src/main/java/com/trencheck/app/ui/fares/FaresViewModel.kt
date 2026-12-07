package com.trencheck.app.ui.fares

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.FareMatrixEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.FareCalculator
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FaresViewMode {
    LIST,
    MAP,
}

data class StationFareRow(
    val destination: StationEntity,
    val fareCentavos: Long,
    val storedValueFareCentavos: Long,
    val sjtFareCentavos: Long,
    val stopCount: Int,
)

data class FaresUiState(
    val selectedLineCode: String = "LRT-1",
    val viewMode: FaresViewMode = FaresViewMode.LIST,
    val ticketMode: TicketMode = TicketMode.BEEP_CARD,
    val commuterType: CommuterType = CommuterType.REGULAR,
    val allStations: List<StationEntity> = emptyList(),
    val lineStations: List<StationEntity> = emptyList(),
    val originStationId: String? = null,
    val previewStationId: String? = null,
    val fareRows: List<StationFareRow> = emptyList(),
    val homeStationId: String? = null,
    val mapOriginStationId: String? = null,
    val mapDestinationStationId: String? = null,
    val resolvedMapFare: ResolvedTripFare? = null,
) {
    val originStation: StationEntity?
        get() = lineStations.firstOrNull { it.id == originStationId }

    val mapOriginStation: StationEntity?
        get() = mapOriginStationId?.let { id -> allStations.firstOrNull { it.id == id } }

    val mapDestinationStation: StationEntity?
        get() = mapDestinationStationId?.let { id -> allStations.firstOrNull { it.id == id } }

    val previewRow: StationFareRow?
        get() = previewStationId
            ?.takeIf { it != originStationId }
            ?.let { targetId -> fareRows.firstOrNull { it.destination.id == targetId } }
}

class FaresViewModel(
    private val preferencesRepository: UserTransitPreferencesRepository,
    private val transitRepository: TransitRepository,
) : ViewModel() {

    private val selectedLine = MutableStateFlow("LRT-1")
    private val viewMode = MutableStateFlow(FaresViewMode.LIST)
    private val ticketModeOverride = MutableStateFlow<TicketMode?>(null)
    private val originOverrideByLine = MutableStateFlow<Map<String, String>>(emptyMap())
    private val previewStationId = MutableStateFlow<String?>(null)
    private val mapOriginStationId = MutableStateFlow<String?>(null)
    private val mapDestinationStationId = MutableStateFlow<String?>(null)

    // In-memory cache for synchronous < 1ms fare recalculation (Doherty Threshold)
    private var cachedPrefs: UserTransitPreferences = UserTransitPreferences()
    private var cachedStations: List<StationEntity> = emptyList()
    private var cachedStationsById: Map<String, StationEntity> = emptyMap()
    private var cachedStationsByLine: Map<String, List<StationEntity>> = emptyMap()
    private var cachedFares: List<FareMatrixEntity> = emptyList()
    private var cachedFaresByPair: Map<Pair<String, String>, FareMatrixEntity> = emptyMap()

    private val _uiState = MutableStateFlow(FaresUiState())
    val uiState: StateFlow<FaresUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        val mapSelectionFlow = combine(mapOriginStationId, mapDestinationStationId) { origin, dest ->
            origin to dest
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                transitRepository.observeAllStations(),
                transitRepository.observeAllFares(),
                combine(
                    selectedLine,
                    viewMode,
                    ticketModeOverride,
                    originOverrideByLine,
                    combine(previewStationId, mapSelectionFlow) { preview, mapSel -> preview to mapSel },
                ) { line, mode, ticket, origins, previewAndMap ->
                    LocalControls(
                        lineCode = line,
                        viewMode = mode,
                        ticketModeOverride = ticket,
                        originOverrides = origins,
                        previewStationId = previewAndMap.first,
                        mapOriginStationId = previewAndMap.second.first,
                        mapDestinationStationId = previewAndMap.second.second,
                    )
                },
            ) { prefs, stations, fares, controls ->
                cachedPrefs = prefs
                cachedStations = stations
                cachedStationsById = stations.associateBy { it.id }
                cachedStationsByLine = stations
                    .groupBy { it.lineCode }
                    .mapValues { (_, list) -> list.sortedBy { it.sequence } }
                cachedFares = fares
                cachedFaresByPair = fares.associateBy { it.originStationId to it.destinationStationId }
                computeUiState(prefs, stations, fares, controls)
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    fun onSelectLine(lineCode: String) {
        selectedLine.value = lineCode
        previewStationId.value = null
        recomputeSynchronously()
    }

    fun onSelectViewMode(mode: FaresViewMode) {
        viewMode.value = mode
        recomputeSynchronously()
    }

    fun onSelectTicketMode(mode: TicketMode) {
        ticketModeOverride.value = mode
        recomputeSynchronously()
    }

    fun onToggleCommuterType() {
        val next = when (_uiState.value.commuterType) {
            CommuterType.REGULAR -> CommuterType.DISCOUNTED
            CommuterType.DISCOUNTED -> CommuterType.REGULAR
        }
        cachedPrefs = cachedPrefs.copy(commuterType = next)
        recomputeSynchronously()
        viewModelScope.launch {
            preferencesRepository.updateCommuterType(next)
        }
    }

    fun onSelectOriginStation(stationId: String) {
        val station = cachedStationsById[stationId]
        val line = station?.lineCode ?: selectedLine.value
        selectedLine.value = line
        originOverrideByLine.update { it + (line to stationId) }
        if (viewMode.value == FaresViewMode.MAP) {
            mapOriginStationId.value = stationId
            mapDestinationStationId.value = null
        }
        previewStationId.value = null
        recomputeSynchronously()
    }

    /**
     * Interactive geographic map tap-to-select state machine:
     * - 1st tap (or tapping when a complete route is already selected, or tapping current origin):
     *   sets tapped station as Origin, clears Destination, and syncs the top ORIGIN bar.
     * - 2nd tap (on any different station, including cross-line):
     *   sets tapped station as Destination and resolves exact same-line or 2-leg transfer fare.
     */
    fun onTapMapStation(station: StationEntity) {
        val currentOrigin = mapOriginStationId.value
        val currentDest = mapDestinationStationId.value

        if (currentOrigin == null || currentDest != null || station.id == currentOrigin) {
            selectedLine.value = station.lineCode
            originOverrideByLine.update { it + (station.lineCode to station.id) }
            mapOriginStationId.value = station.id
            mapDestinationStationId.value = null
        } else {
            mapDestinationStationId.value = station.id
        }
        recomputeSynchronously()
    }

    fun onClearMapRoute() {
        mapOriginStationId.value = null
        mapDestinationStationId.value = null
        recomputeSynchronously()
    }

    fun onTapStationRow(stationId: String) {
        onSelectOriginStation(stationId)
    }

    fun onDismissPreview() {
        previewStationId.value = null
        recomputeSynchronously()
    }

    private fun recomputeSynchronously() {
        if (cachedStations.isEmpty()) return
        val controls = LocalControls(
            lineCode = selectedLine.value,
            viewMode = viewMode.value,
            ticketModeOverride = ticketModeOverride.value,
            originOverrides = originOverrideByLine.value,
            previewStationId = previewStationId.value,
            mapOriginStationId = mapOriginStationId.value,
            mapDestinationStationId = mapDestinationStationId.value,
        )
        _uiState.value = computeUiState(cachedPrefs, cachedStations, cachedFares, controls)
    }

    private fun computeUiState(
        prefs: UserTransitPreferences,
        stations: List<StationEntity>,
        fares: List<FareMatrixEntity>,
        controls: LocalControls,
    ): FaresUiState {
        val lineStations = stations
            .filter { it.lineCode == controls.lineCode }
            .sortedBy { it.sequence }

        val effectiveTicketMode = controls.ticketModeOverride ?: prefs.defaultTicketMode
        val defaultOrigin = prefs.homeStationId
            ?.takeIf { homeId -> lineStations.any { it.id == homeId } }
            ?: lineStations.firstOrNull()?.id

        val originId = controls.originOverrides[controls.lineCode]
            ?.takeIf { id -> lineStations.any { it.id == id } }
            ?: defaultOrigin

        val originStation = lineStations.firstOrNull { it.id == originId }
        val fareLookup: Map<String, FareMatrixEntity> = if (originId != null) {
            fares
                .filter { it.lineCode == controls.lineCode && it.originStationId == originId }
                .associateBy { it.destinationStationId }
        } else {
            emptyMap()
        }

        val rows = lineStations.mapNotNull { dest ->
            val entry = fareLookup[dest.id] ?: return@mapNotNull null
            val svFare = FareCalculator.applyDiscount(entry.storedValueCentavos, prefs.commuterType)
            val sjtFare = FareCalculator.applyDiscount(entry.sjtCentavos, prefs.commuterType)
            val activeFare = when (effectiveTicketMode) {
                TicketMode.BEEP_CARD -> svFare
                TicketMode.SJT -> sjtFare
            }
            val stops = originStation?.let { abs(dest.sequence - it.sequence) } ?: 0
            StationFareRow(
                destination = dest,
                fareCentavos = activeFare,
                storedValueFareCentavos = svFare,
                sjtFareCentavos = sjtFare,
                stopCount = stops,
            )
        }

        val activePreview = controls.previewStationId
            ?.takeIf { id -> id != originId && lineStations.any { it.id == id } }

        val validMapOriginId = controls.mapOriginStationId?.takeIf { cachedStationsById.containsKey(it) }
        val validMapDestId = controls.mapDestinationStationId
            ?.takeIf { it != validMapOriginId && cachedStationsById.containsKey(it) }
        val resolvedMapFare = if (validMapOriginId != null && validMapDestId != null) {
            FareCalculator.resolveFareInMemory(
                stationsById = cachedStationsById,
                stationsByLine = cachedStationsByLine,
                faresByPair = cachedFaresByPair,
                originStationId = validMapOriginId,
                destinationStationId = validMapDestId,
                ticketMode = effectiveTicketMode,
                commuterType = prefs.commuterType,
            )
        } else {
            null
        }

        return FaresUiState(
            selectedLineCode = controls.lineCode,
            viewMode = controls.viewMode,
            ticketMode = effectiveTicketMode,
            commuterType = prefs.commuterType,
            allStations = stations,
            lineStations = lineStations,
            originStationId = originId,
            previewStationId = activePreview,
            fareRows = rows,
            homeStationId = prefs.homeStationId,
            mapOriginStationId = validMapOriginId,
            mapDestinationStationId = validMapDestId,
            resolvedMapFare = resolvedMapFare,
        )
    }

    private data class LocalControls(
        val lineCode: String,
        val viewMode: FaresViewMode,
        val ticketModeOverride: TicketMode?,
        val originOverrides: Map<String, String>,
        val previewStationId: String?,
        val mapOriginStationId: String?,
        val mapDestinationStationId: String?,
    )

    class Factory(
        private val preferencesRepository: UserTransitPreferencesRepository,
        private val transitRepository: TransitRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FaresViewModel::class.java))
            return FaresViewModel(preferencesRepository, transitRepository) as T
        }
    }
}
