package com.trencheck.app.ui.onboarding

import com.trencheck.app.data.local.db.BeepCardEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.MetroManilaStations
import com.trencheck.app.data.model.RailLine
import com.trencheck.app.data.model.RailStation
import com.trencheck.app.data.model.TicketMode
import java.math.BigDecimal
import java.math.RoundingMode

enum class OnboardingStep(val stepNumber: Int) {
    WELCOME(1),
    FARE_AND_TICKET(2),
    BEEP_CARD(3),
    HOME_STATION(4),
    ;

    fun next(): OnboardingStep = when (this) {
        WELCOME -> FARE_AND_TICKET
        FARE_AND_TICKET -> BEEP_CARD
        BEEP_CARD -> HOME_STATION
        HOME_STATION -> HOME_STATION
    }

    fun previous(): OnboardingStep = when (this) {
        WELCOME -> WELCOME
        FARE_AND_TICKET -> WELCOME
        BEEP_CARD -> FARE_AND_TICKET
        HOME_STATION -> BEEP_CARD
    }

    companion object {
        const val TOTAL_STEPS = 4
    }
}

data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.WELCOME,
    val commuterType: CommuterType = CommuterType.REGULAR,
    val defaultTicketMode: TicketMode = TicketMode.BEEP_CARD,
    val cardLabel: String = DEFAULT_CARD_LABEL,
    val balanceInput: String = "",
    val lowBalanceThresholdCentavos: Long = BeepCardEntity.DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS,
    val lastFourDigitsInput: String = "",
    val beepCardError: String? = null,
    val beepCardSkipped: Boolean = false,
    val selectedLineFilter: RailLine? = null,
    val stationSearchQuery: String = "",
    val selectedHomeStationId: String? = null,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val completed: Boolean = false,
) {
    val filteredStations: List<RailStation>
        get() = MetroManilaStations.filter(selectedLineFilter, stationSearchQuery)

    val selectedHomeStation: RailStation?
        get() = MetroManilaStations.findById(selectedHomeStationId)

    val parsedBalanceCentavos: Long?
        get() = parsePesoInputToCentavos(balanceInput)

    val willSaveBeepCard: Boolean
        get() = !beepCardSkipped && parsedBalanceCentavos != null

    companion object {
        const val DEFAULT_CARD_LABEL = "Main Beep"
    }
}

/**
 * Parses a Philippine Peso user input string (e.g. "150", "150.5", "150.50") into exact centavos.
 * Returns null if blank, malformed, negative, has more than 2 decimal places, or exceeds ₱10,000.00.
 */
fun parsePesoInputToCentavos(raw: String): Long? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val decimal = trimmed.toBigDecimalOrNull() ?: return null
    if (decimal < BigDecimal.ZERO) return null
    if (decimal.scale() > 2) return null

    val centavosBigDecimal = decimal
        .movePointRight(2)
        .setScale(0, RoundingMode.UNNECESSARY)

    val centavos = runCatching { centavosBigDecimal.longValueExact() }.getOrNull() ?: return null
    if (centavos > BeepCardEntity.MAX_BALANCE_CENTAVOS) return null
    return centavos
}
