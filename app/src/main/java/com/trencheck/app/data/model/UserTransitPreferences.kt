package com.trencheck.app.data.model

enum class CommuterType(val discountMultiplier: Double) {
    REGULAR(1.0),
    DISCOUNTED(0.50), // Student, Senior Citizen, PWD
}

enum class TicketMode {
    BEEP_CARD, // Deducts stored-value fare from local Beep card balance
    SJT,       // Single Journey Ticket mode; no Beep card balance deduction
}

data class UserTransitPreferences(
    val commuterType: CommuterType = CommuterType.REGULAR,
    val defaultTicketMode: TicketMode = TicketMode.BEEP_CARD,
    val activeBeepCardId: Long? = null,
    val homeStationId: String? = null,
    val onboardingCompleted: Boolean = false,
    val tutorialCompleted: Boolean = false,
)
