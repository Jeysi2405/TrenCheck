package com.trencheck.app.ui.gates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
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
)

class GatesViewModel(
    private val transitRepository: TransitRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(GateFilter.ALL)

    private val _uiState = MutableStateFlow(
        GatesUiState(interchangeGuides = transitRepository.getInterchangeGuides()),
    )
    val uiState: StateFlow<GatesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        viewModelScope.launch {
            combine(
                transitRepository.observeAllGateGuides(),
                searchQuery,
                selectedFilter,
            ) { allGuides, query, filter ->
                val trimmed = query.trim().lowercase(Locale.ROOT)
                val filteredGuides = allGuides.filter { guide ->
                    val matchesFilter = when (filter) {
                        GateFilter.ALL -> true
                        GateFilter.LRT_1 -> guide.lineCode == "LRT-1"
                        GateFilter.LRT_2 -> guide.lineCode == "LRT-2"
                        GateFilter.MRT_3 -> guide.lineCode == "MRT-3"
                        GateFilter.TRANSFERS -> guide.isTransferHub
                    }
                    if (!matchesFilter) return@filter false
                    if (trimmed.isEmpty()) return@filter true
                    guide.stationName.lowercase(Locale.ROOT).contains(trimmed) ||
                        guide.stationCode.lowercase(Locale.ROOT).contains(trimmed) ||
                        guide.landmarks.lowercase(Locale.ROOT).contains(trimmed) ||
                        guide.boundAEntrance.lowercase(Locale.ROOT).contains(trimmed) ||
                        guide.boundBEntrance.lowercase(Locale.ROOT).contains(trimmed) ||
                        guide.lineCode.lowercase(Locale.ROOT).contains(trimmed)
                }

                val allTransfers = transitRepository.getInterchangeGuides()
                val filteredTransfers = if (trimmed.isEmpty()) {
                    allTransfers
                } else {
                    allTransfers.filter { transfer ->
                        transfer.title.lowercase(Locale.ROOT).contains(trimmed) ||
                            transfer.steps.any { it.lowercase(Locale.ROOT).contains(trimmed) } ||
                            transfer.note.lowercase(Locale.ROOT).contains(trimmed)
                    }
                }

                GatesUiState(
                    searchQuery = query,
                    selectedFilter = filter,
                    gateGuides = filteredGuides,
                    interchangeGuides = filteredTransfers,
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query.take(40)
    }

    fun onSelectFilter(filter: GateFilter) {
        selectedFilter.value = filter
    }

    fun focusStationQuery(stationQuery: String) {
        selectedFilter.value = GateFilter.ALL
        searchQuery.value = stationQuery.take(40)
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
