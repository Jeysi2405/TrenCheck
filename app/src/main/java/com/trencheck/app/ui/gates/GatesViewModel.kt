package com.trencheck.app.ui.gates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.repository.TransitRepository
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class GateFilter(val label: String) {
    ALL("All"),
    LRT_1("LRT-1"),
    LRT_2("LRT-2"),
    MRT_3("MRT-3"),
    TRANSFERS("Transfers"),
}

data class GatesUiState(
    val searchQuery: String = "",
    val selectedFilter: GateFilter = GateFilter.ALL,
    val gateGuides: List<GateGuideEntity> = emptyList(),
    val interchangeGuides: List<InterchangeGuide> = emptyList(),
    val formerNamesByStationId: Map<String, String> = emptyMap(),
)

class GatesViewModel(
    private val transitRepository: TransitRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(GateFilter.ALL)

    // In-memory caches for instant (< 1ms) synchronous search & filter updates
    private var cachedGuides: List<GateGuideEntity> = emptyList()
    private var cachedStations: List<StationEntity> = emptyList()
    private val allInterchangeGuides: List<InterchangeGuide> = transitRepository.getInterchangeGuides()

    private val _uiState = MutableStateFlow(
        GatesUiState(interchangeGuides = allInterchangeGuides),
    )
    val uiState: StateFlow<GatesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        viewModelScope.launch {
            combine(
                transitRepository.observeAllGateGuides(),
                transitRepository.observeAllStations(),
                searchQuery,
                selectedFilter,
            ) { allGuides, allStations, query, filter ->
                cachedGuides = allGuides
                cachedStations = allStations
                computeUiState(allGuides, allStations, query, filter)
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val bounded = query.take(40)
        searchQuery.value = bounded
        recomputeSynchronously()
    }

    fun onSelectFilter(filter: GateFilter) {
        selectedFilter.value = filter
        recomputeSynchronously()
    }

    fun focusStationQuery(stationQuery: String) {
        val bounded = stationQuery.take(40)
        selectedFilter.value = GateFilter.ALL
        searchQuery.value = bounded
        recomputeSynchronously()
    }

    private fun recomputeSynchronously() {
        if (cachedGuides.isEmpty() && cachedStations.isEmpty()) return
        _uiState.value = computeUiState(
            allGuides = cachedGuides,
            allStations = cachedStations,
            query = searchQuery.value,
            filter = selectedFilter.value,
        )
    }

    private fun computeUiState(
        allGuides: List<GateGuideEntity>,
        allStations: List<StationEntity>,
        query: String,
        filter: GateFilter,
    ): GatesUiState {
        val stationsById = allStations.associateBy { it.id }
        val formerNames = allStations
            .mapNotNull { station ->
                val note = station.segmentNote?.takeIf { it.startsWith("Formerly", ignoreCase = true) }
                if (note != null) station.id to note else null
            }
            .toMap()

        val trimmed = query.trim().lowercase(Locale.ROOT)
        val orderedGuides = allGuides.sortedWith(
            compareBy<GateGuideEntity> { lineSortOrder(it.lineCode) }
                .thenBy { stationsById[it.stationId]?.sequence ?: Int.MAX_VALUE }
                .thenBy { it.stationName },
        )

        val filteredGuides = orderedGuides.filter { guide ->
            val matchesFilter = when (filter) {
                GateFilter.ALL -> true
                GateFilter.LRT_1 -> guide.lineCode == "LRT-1"
                GateFilter.LRT_2 -> guide.lineCode == "LRT-2"
                GateFilter.MRT_3 -> guide.lineCode == "MRT-3"
                GateFilter.TRANSFERS -> guide.isTransferHub
            }
            if (!matchesFilter) return@filter false
            if (trimmed.isEmpty()) return@filter true

            val formerName = formerNames[guide.stationId].orEmpty()
            guide.stationName.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.stationCode.lowercase(Locale.ROOT).contains(trimmed) ||
                formerName.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.boundALabel.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.boundAEntrance.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.boundBLabel.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.boundBEntrance.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.concourseNote.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.landmarks.lowercase(Locale.ROOT).contains(trimmed) ||
                guide.lineCode.lowercase(Locale.ROOT).contains(trimmed)
        }

        val filteredTransfers = if (trimmed.isEmpty()) {
            allInterchangeGuides
        } else {
            allInterchangeGuides.filter { transfer ->
                transfer.title.lowercase(Locale.ROOT).contains(trimmed) ||
                    transfer.linesLabel.lowercase(Locale.ROOT).contains(trimmed) ||
                    transfer.steps.any { it.lowercase(Locale.ROOT).contains(trimmed) } ||
                    transfer.note.lowercase(Locale.ROOT).contains(trimmed)
            }
        }

        return GatesUiState(
            searchQuery = query,
            selectedFilter = filter,
            gateGuides = filteredGuides,
            interchangeGuides = filteredTransfers,
            formerNamesByStationId = formerNames,
        )
    }

    private fun lineSortOrder(lineCode: String): Int = when (lineCode) {
        "LRT-1" -> 0
        "LRT-2" -> 1
        "MRT-3" -> 2
        else -> 3
    }

    class Factory(
        private val transitRepository: TransitRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(GatesViewModel::class.java))
            return GatesViewModel(transitRepository) as T
        }
    }
}
