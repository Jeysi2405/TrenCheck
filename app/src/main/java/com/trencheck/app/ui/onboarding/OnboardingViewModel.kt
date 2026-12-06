package com.trencheck.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trencheck.app.data.local.db.BeepCardEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.RailLine
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val preferencesRepository: UserTransitPreferencesRepository,
    private val beepCardRepository: BeepCardRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onContinueFromWelcome() {
        _uiState.update { it.copy(currentStep = OnboardingStep.FARE_AND_TICKET) }
    }

    fun onBack() {
        _uiState.update { state ->
            state.copy(
                currentStep = state.currentStep.previous(),
                beepCardError = null,
                saveError = null,
            )
        }
    }

    fun onSelectCommuterType(type: CommuterType) {
        _uiState.update { it.copy(commuterType = type) }
    }

    fun onSelectTicketMode(mode: TicketMode) {
        _uiState.update { it.copy(defaultTicketMode = mode) }
    }

    fun onContinueFromFareAndTicket() {
        _uiState.update { it.copy(currentStep = OnboardingStep.BEEP_CARD, beepCardError = null) }
    }

    fun onCardLabelChange(label: String) {
        val sanitized = label.take(24)
        _uiState.update { it.copy(cardLabel = sanitized, beepCardError = null) }
    }

    fun onBalanceInputChange(raw: String) {
        // Keep digits and at most one decimal point with up to 2 decimal places
        val filtered = buildString {
            var dotSeen = false
            var decimals = 0
            for (ch in raw) {
                when {
                    ch.isDigit() -> {
                        if (!dotSeen || decimals < 2) {
                            append(ch)
                            if (dotSeen) decimals++
                        }
                    }
                    ch == '.' && !dotSeen -> {
                        dotSeen = true
                        append(ch)
                    }
                }
            }
        }.take(8)

        _uiState.update {
            it.copy(
                balanceInput = filtered,
                beepCardSkipped = false,
                beepCardError = null,
            )
        }
    }

    fun onQuickBalanceSelected(pesos: Int) {
        _uiState.update {
            it.copy(
                balanceInput = "$pesos.00",
                beepCardSkipped = false,
                beepCardError = null,
            )
        }
    }

    fun onLowBalanceThresholdSelected(centavos: Long) {
        _uiState.update { it.copy(lowBalanceThresholdCentavos = centavos) }
    }

    fun onLastFourDigitsChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(4)
        _uiState.update {
            it.copy(
                lastFourDigitsInput = digitsOnly,
                beepCardError = null,
            )
        }
    }

    fun onSkipBeepCard() {
        _uiState.update {
            it.copy(
                beepCardSkipped = true,
                beepCardError = null,
                currentStep = OnboardingStep.HOME_STATION,
            )
        }
    }

    fun onContinueFromBeepCard() {
        val state = _uiState.value
        val balanceText = state.balanceInput.trim()

        if (balanceText.isEmpty()) {
            // Proceeding without entering a balance skips adding a Beep card cleanly
            onSkipBeepCard()
            return
        }

        val balanceCentavos = parsePesoInputToCentavos(balanceText)
        if (balanceCentavos == null) {
            _uiState.update {
                it.copy(beepCardError = "Enter an amount from ₱0.00 to ₱10,000.00.")
            }
            return
        }

        val lastFour = state.lastFourDigitsInput.trim()
        if (lastFour.isNotEmpty() && lastFour.length != 4) {
            _uiState.update {
                it.copy(beepCardError = "Card digits must be 4 numbers or left blank.")
            }
            return
        }

        _uiState.update {
            it.copy(
                beepCardSkipped = false,
                beepCardError = null,
                currentStep = OnboardingStep.HOME_STATION,
            )
        }
    }

    fun onLineFilterSelected(line: RailLine?) {
        _uiState.update { it.copy(selectedLineFilter = line) }
    }

    fun onStationSearchQueryChange(query: String) {
        _uiState.update { it.copy(stationSearchQuery = query.take(40)) }
    }

    fun onHomeStationSelected(stationId: String?) {
        _uiState.update { state ->
            val nextSelection = if (state.selectedHomeStationId == stationId) null else stationId
            state.copy(selectedHomeStationId = nextSelection)
        }
    }

    fun onFinishOnboarding(skipHomeStation: Boolean = false) {
        val snapshot = _uiState.value
        if (snapshot.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                val activeBeepCardId: Long? = if (!snapshot.beepCardSkipped && snapshot.balanceInput.isNotBlank()) {
                    val centavos = parsePesoInputToCentavos(snapshot.balanceInput)
                    if (centavos != null) {
                        val trimmedLabel = snapshot.cardLabel.trim()
                            .ifEmpty { OnboardingUiState.DEFAULT_CARD_LABEL }
                        val trimmedLastFour = snapshot.lastFourDigitsInput.trim()
                            .takeIf { it.length == 4 }
                        beepCardRepository.addCard(
                            BeepCardEntity(
                                label = trimmedLabel,
                                balanceCentavos = centavos,
                                lowBalanceThresholdCentavos = snapshot.lowBalanceThresholdCentavos,
                                lastFourDigits = trimmedLastFour,
                            ),
                        )
                    } else {
                        null
                    }
                } else {
                    null
                }

                val preferences = UserTransitPreferences(
                    commuterType = snapshot.commuterType,
                    defaultTicketMode = snapshot.defaultTicketMode,
                    activeBeepCardId = activeBeepCardId,
                    homeStationId = if (skipHomeStation) null else snapshot.selectedHomeStationId,
                    onboardingCompleted = true,
                )
                preferencesRepository.savePreferences(preferences)

                _uiState.update { it.copy(isSaving = false, completed = true) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveError = "Could not save setup. Try again.",
                    )
                }
            }
        }
    }

    class Factory(
        private val preferencesRepository: UserTransitPreferencesRepository,
        private val beepCardRepository: BeepCardRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(OnboardingViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return OnboardingViewModel(
                preferencesRepository = preferencesRepository,
                beepCardRepository = beepCardRepository,
            ) as T
        }
    }
}
