package com.trencheck.app.ui.cards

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
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CardsUiState(
    val preferences: UserTransitPreferences = UserTransitPreferences(),
    val cards: List<BeepCardEntity> = emptyList(),
    val stations: List<StationEntity> = emptyList(),
    val recentTrips: List<TripLogEntity> = emptyList(),
) {
    val homeStation: StationEntity?
        get() = stations.firstOrNull { it.id == preferences.homeStationId }
}

class CardsViewModel(
    private val preferencesRepository: UserTransitPreferencesRepository,
    private val beepCardRepository: BeepCardRepository,
    private val transitRepository: TransitRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardsUiState())
    val uiState: StateFlow<CardsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            transitRepository.ensureSeeded()
        }

        viewModelScope.launch {
            combine(
                preferencesRepository.preferences,
                beepCardRepository.observeAllCards(),
                transitRepository.observeAllStations(),
                transitRepository.observeRecentTrips(limit = 40),
            ) { prefs, cards, stations, trips ->
                CardsUiState(
                    preferences = prefs,
                    cards = cards,
                    stations = stations,
                    recentTrips = trips,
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
            // Make newly added card active if none is selected yet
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

    class Factory(
        private val preferencesRepository: UserTransitPreferencesRepository,
        private val beepCardRepository: BeepCardRepository,
        private val transitRepository: TransitRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(CardsViewModel::class.java))
            return CardsViewModel(
                preferencesRepository = preferencesRepository,
                beepCardRepository = beepCardRepository,
                transitRepository = transitRepository,
            ) as T
        }
    }
}
