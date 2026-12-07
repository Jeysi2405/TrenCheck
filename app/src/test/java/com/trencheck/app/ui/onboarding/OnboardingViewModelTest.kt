package com.trencheck.app.ui.onboarding

import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.MetroManilaStations
import com.trencheck.app.data.model.RailLine
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.BeepCardRepository
import com.trencheck.app.data.repository.UserTransitPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakePreferencesRepository: FakeUserTransitPreferencesRepository
    private lateinit var fakeBeepCardRepository: FakeBeepCardRepository
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakePreferencesRepository = FakeUserTransitPreferencesRepository()
        fakeBeepCardRepository = FakeBeepCardRepository()
        viewModel = OnboardingViewModel(
            preferencesRepository = fakePreferencesRepository,
            beepCardRepository = fakeBeepCardRepository,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fullFourStepFlow_persistsPreferencesAndBeepCard() = runTest {
        assertEquals(OnboardingStep.WELCOME, viewModel.uiState.value.currentStep)

        viewModel.onContinueFromWelcome()
        assertEquals(OnboardingStep.FARE_AND_TICKET, viewModel.uiState.value.currentStep)

        viewModel.onSelectCommuterType(CommuterType.DISCOUNTED)
        viewModel.onSelectTicketMode(TicketMode.BEEP_CARD)
        viewModel.onContinueFromFareAndTicket()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)

        viewModel.onCardLabelChange("Student Beep")
        viewModel.onBalanceInputChange("150.50")
        viewModel.onLowBalanceThresholdSelected(3_000L)
        viewModel.onLastFourDigitsChange("4821")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.HOME_STATION, viewModel.uiState.value.currentStep)

        viewModel.onLineFilterSelected(RailLine.LRT_1)
        viewModel.onStationSearchQueryChange("PITX")
        assertEquals(1, viewModel.uiState.value.filteredStations.size)
        viewModel.onHomeStationSelected("LRT1-PIT")

        viewModel.onFinishOnboarding()
        advanceUntilIdle()

        val savedPrefs = fakePreferencesRepository.current
        assertTrue(savedPrefs.onboardingCompleted)
        assertEquals(CommuterType.DISCOUNTED, savedPrefs.commuterType)
        assertEquals(0.50, savedPrefs.commuterType.discountMultiplier, 0.0001)
        assertEquals(TicketMode.BEEP_CARD, savedPrefs.defaultTicketMode)
        assertEquals("LRT1-PIT", savedPrefs.homeStationId)
        assertNotNull(savedPrefs.activeBeepCardId)

        val savedCard = fakeBeepCardRepository.cards.single()
        assertEquals(savedPrefs.activeBeepCardId, savedCard.id)
        assertEquals("Student Beep", savedCard.label)
        assertEquals(15_050L, savedCard.balanceCentavos)
        assertEquals(3_000L, savedCard.lowBalanceThresholdCentavos)
        assertEquals("4821", savedCard.lastFourDigits)
        assertTrue(viewModel.uiState.value.completed)
    }

    @Test
    fun sjtFlow_withSkippedBeepCardAndSkippedHomeStation_savesNullOptionalFields() = runTest {
        viewModel.onContinueFromWelcome()
        viewModel.onSelectCommuterType(CommuterType.REGULAR)
        viewModel.onSelectTicketMode(TicketMode.SJT)
        viewModel.onContinueFromFareAndTicket()

        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.HOME_STATION, viewModel.uiState.value.currentStep)

        viewModel.onFinishOnboarding(skipHomeStation = true)
        advanceUntilIdle()

        val savedPrefs = fakePreferencesRepository.current
        assertTrue(savedPrefs.onboardingCompleted)
        assertEquals(CommuterType.REGULAR, savedPrefs.commuterType)
        assertEquals(1.0, savedPrefs.commuterType.discountMultiplier, 0.0001)
        assertEquals(TicketMode.SJT, savedPrefs.defaultTicketMode)
        assertNull(savedPrefs.activeBeepCardId)
        assertNull(savedPrefs.homeStationId)
        assertTrue(fakeBeepCardRepository.cards.isEmpty())
    }

    @Test
    fun beepCardValidation_blocksInvalidAmountAndPartialDigits() {
        viewModel.onContinueFromWelcome()
        viewModel.onContinueFromFareAndTicket()

        viewModel.onBalanceInputChange("15000")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)
        assertNotNull(viewModel.uiState.value.beepCardError)

        viewModel.onBalanceInputChange("100.00")
        viewModel.onLastFourDigitsChange("12")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)
        assertNotNull(viewModel.uiState.value.beepCardError)

        viewModel.onLastFourDigitsChange("")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.HOME_STATION, viewModel.uiState.value.currentStep)
        assertNull(viewModel.uiState.value.beepCardError)
    }

    @Test
    fun pesoParser_handlesValidAndInvalidInputsAccurately() {
        assertEquals(0L, parsePesoInputToCentavos("0"))
        assertEquals(15_000L, parsePesoInputToCentavos("150"))
        assertEquals(15_050L, parsePesoInputToCentavos("150.5"))
        assertEquals(15_050L, parsePesoInputToCentavos("150.50"))
        assertEquals(1_000_000L, parsePesoInputToCentavos("10000.00"))
        assertNull(parsePesoInputToCentavos(""))
        assertNull(parsePesoInputToCentavos("-5"))
        assertNull(parsePesoInputToCentavos("10.123"))
        assertNull(parsePesoInputToCentavos("10000.01"))
    }

    @Test
    fun metroManilaStations_includesCaviteExtensionLrt2AndMrt3() {
        val lrt1 = MetroManilaStations.filter(RailLine.LRT_1, "")
        val lrt2 = MetroManilaStations.filter(RailLine.LRT_2, "")
        val mrt3 = MetroManilaStations.filter(RailLine.MRT_3, "")

        assertEquals(25, lrt1.size)
        assertEquals(13, lrt2.size)
        assertEquals(13, mrt3.size)
        assertEquals(51, MetroManilaStations.all.size)

        assertNotNull(MetroManilaStations.findById("LRT1-RED"))
        assertNotNull(MetroManilaStations.findById("LRT1-MIA"))
        assertNotNull(MetroManilaStations.findById("LRT1-PIT"))
        assertNotNull(MetroManilaStations.findById("LRT1-NIN"))
        assertNotNull(MetroManilaStations.findById("LRT1-DRS"))
    }
}

internal class FakeUserTransitPreferencesRepository(
    initial: UserTransitPreferences = UserTransitPreferences(),
) : UserTransitPreferencesRepository {
    private val state = MutableStateFlow(initial)
    val current: UserTransitPreferences get() = state.value

    override val preferences: Flow<UserTransitPreferences> = state

    override suspend fun savePreferences(preferences: UserTransitPreferences) {
        state.value = preferences
    }

    override suspend fun updateCommuterType(type: CommuterType) {
        state.value = state.value.copy(commuterType = type)
    }

    override suspend fun updateDefaultTicketMode(mode: TicketMode) {
        state.value = state.value.copy(defaultTicketMode = mode)
    }

    override suspend fun updateActiveBeepCardId(cardId: Long?) {
        state.value = state.value.copy(activeBeepCardId = cardId)
    }

    override suspend fun updateHomeStationId(stationId: String?) {
        state.value = state.value.copy(homeStationId = stationId)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        state.value = state.value.copy(onboardingCompleted = completed)
    }

    override suspend fun setTutorialCompleted(completed: Boolean) {
        state.value = state.value.copy(tutorialCompleted = completed)
    }

    override suspend fun reset() {
        state.value = UserTransitPreferences()
    }
}

internal class FakeBeepCardRepository(
    initialCards: List<BeepCardEntity> = emptyList(),
) : BeepCardRepository {
    private val state = MutableStateFlow(initialCards)
    private var nextId = (initialCards.maxOfOrNull { it.id } ?: 0L) + 1L
    val cards: List<BeepCardEntity> get() = state.value

    override suspend fun addCard(card: BeepCardEntity): Long {
        val assigned = if (card.id == 0L) card.copy(id = nextId++) else card
        state.value = state.value + assigned
        return assigned.id
    }

    override suspend fun updateCard(card: BeepCardEntity) {
        state.value = state.value.map { if (it.id == card.id) card else it }
    }

    override suspend fun getCardById(cardId: Long): BeepCardEntity? {
        return state.value.firstOrNull { it.id == cardId }
    }

    override suspend fun getAllCards(): List<BeepCardEntity> = state.value

    override fun observeCardById(cardId: Long): Flow<BeepCardEntity?> {
        return state.map { list -> list.firstOrNull { it.id == cardId } }
    }

    override fun observeAllCards(): Flow<List<BeepCardEntity>> = state

    override suspend fun adjustBalance(cardId: Long, newBalanceCentavos: Long): BeepCardEntity? {
        val target = getCardById(cardId) ?: return null
        val updated = target.copy(balanceCentavos = newBalanceCentavos.coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS))
        updateCard(updated)
        return updated
    }

    override suspend fun reloadBalance(cardId: Long, deltaCentavos: Long): BeepCardEntity? {
        val target = getCardById(cardId) ?: return null
        val updated = target.copy(
            balanceCentavos = (target.balanceCentavos + deltaCentavos).coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS),
        )
        updateCard(updated)
        return updated
    }

    override suspend fun deductFare(cardId: Long, fareCentavos: Long): BeepCardEntity? {
        val target = getCardById(cardId) ?: return null
        val updated = target.copy(balanceCentavos = (target.balanceCentavos - fareCentavos).coerceAtLeast(0L))
        updateCard(updated)
        return updated
    }

    override suspend fun deleteCard(cardId: Long) {
        state.value = state.value.filterNot { it.id == cardId }
    }

    override suspend fun clearAllCards() {
        state.value = emptyList()
    }
}
