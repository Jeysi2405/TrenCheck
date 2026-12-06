package com.trencheck.app.ui.onboarding

import com.trencheck.app.data.local.db.BeepCardEntity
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

        // Step 1 -> Step 2
        viewModel.onContinueFromWelcome()
        assertEquals(OnboardingStep.FARE_AND_TICKET, viewModel.uiState.value.currentStep)

        // Step 2: Discounted commuter using Beep card
        viewModel.onSelectCommuterType(CommuterType.DISCOUNTED)
        viewModel.onSelectTicketMode(TicketMode.BEEP_CARD)
        viewModel.onContinueFromFareAndTicket()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)

        // Step 3: Add Beep card
        viewModel.onCardLabelChange("Student Beep")
        viewModel.onBalanceInputChange("150.50")
        viewModel.onLowBalanceThresholdSelected(3_000L)
        viewModel.onLastFourDigitsChange("4821")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.HOME_STATION, viewModel.uiState.value.currentStep)

        // Step 4: Select Cavite Extension Phase 1 station (PITX)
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

        // Skip Beep card
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.HOME_STATION, viewModel.uiState.value.currentStep)

        // Skip Home station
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

        // Exceeds ₱10,000.00 cap
        viewModel.onBalanceInputChange("15000")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)
        assertNotNull(viewModel.uiState.value.beepCardError)

        // Valid amount but incomplete last 4 digits
        viewModel.onBalanceInputChange("100.00")
        viewModel.onLastFourDigitsChange("12")
        viewModel.onContinueFromBeepCard()
        assertEquals(OnboardingStep.BEEP_CARD, viewModel.uiState.value.currentStep)
        assertNotNull(viewModel.uiState.value.beepCardError)

        // Clear last 4 digits -> advances cleanly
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

        // Verify Cavite Extension Phase 1 stations exist
        assertNotNull(MetroManilaStations.findById("LRT1-RED"))
        assertNotNull(MetroManilaStations.findById("LRT1-MIA"))
        assertNotNull(MetroManilaStations.findById("LRT1-PIT"))
        assertNotNull(MetroManilaStations.findById("LRT1-NIN"))
        assertNotNull(MetroManilaStations.findById("LRT1-DRS"))
    }
}

private class FakeUserTransitPreferencesRepository : UserTransitPreferencesRepository {
    private val state = MutableStateFlow(UserTransitPreferences())
    val current: UserTransitPreferences get() = state.value

    override val preferences: Flow<UserTransitPreferences> = state

    override suspend fun savePreferences(preferences: UserTransitPreferences) {
        state.value = preferences
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        state.value = state.value.copy(onboardingCompleted = completed)
    }

    override suspend fun reset() {
        state.value = UserTransitPreferences()
    }
}

private class FakeBeepCardRepository : BeepCardRepository {
    private val state = MutableStateFlow<List<BeepCardEntity>>(emptyList())
    private var nextId = 1L
    val cards: List<BeepCardEntity> get() = state.value

    override suspend fun addCard(card: BeepCardEntity): Long {
        val assigned = card.copy(id = nextId++)
        state.value = state.value + assigned
        return assigned.id
    }

    override fun observeCardById(cardId: Long): Flow<BeepCardEntity?> {
        return state.map { list -> list.firstOrNull { it.id == cardId } }
    }

    override fun observeAllCards(): Flow<List<BeepCardEntity>> = state

    override suspend fun clearAllCards() {
        state.value = emptyList()
    }
}
