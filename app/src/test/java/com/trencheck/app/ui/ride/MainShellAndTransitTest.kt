package com.trencheck.app.ui.ride

import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.FareMatrixEntity
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.StationGeoCoordinates
import com.trencheck.app.data.local.TransitOfflineSeedData
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.data.repository.FareCalculator
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.data.repository.TransitRepository
import com.trencheck.app.domain.geofence.StopAlertController
import com.trencheck.app.domain.geofence.StopAlertState
import com.trencheck.app.ui.fares.FaresViewModel
import com.trencheck.app.ui.gates.GateFilter
import com.trencheck.app.ui.gates.GatesViewModel
import com.trencheck.app.ui.onboarding.FakeBeepCardRepository
import com.trencheck.app.ui.onboarding.FakeUserTransitPreferencesRepository
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainShellAndTransitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun offlineSeedData_coversAllLinesCaviteExtFareMatrixAndGateGuides() {
        val stations = TransitOfflineSeedData.stations
        val fares = TransitOfflineSeedData.buildFareMatrix()
        val gates = TransitOfflineSeedData.gateGuides
        val interchanges = TransitOfflineSeedData.interchangeGuides

        assertEquals(51, stations.size)
        assertEquals(25, stations.count { it.lineCode == "LRT-1" })
        assertEquals(13, stations.count { it.lineCode == "LRT-2" })
        assertEquals(13, stations.count { it.lineCode == "MRT-3" })
        // 25*25 + 13*13 + 13*13 = 963 directed station pairs
        assertEquals(963, fares.size)
        assertEquals(51, gates.size)
        assertEquals(3, interchanges.size)

        // Verify exact LRT-1 checkpoints from FPJ (symmetric)
        fun assertLrt1(a: String, b: String, svPesos: Long, sjtPesos: Long) {
            val forward = fares.first { it.originStationId == a && it.destinationStationId == b }
            val reverse = fares.first { it.originStationId == b && it.destinationStationId == a }
            assertEquals(svPesos * 100L, forward.storedValueCentavos)
            assertEquals(sjtPesos * 100L, forward.sjtCentavos)
            assertEquals(svPesos * 100L, reverse.storedValueCentavos)
            assertEquals(sjtPesos * 100L, reverse.sjtCentavos)
        }
        assertLrt1("LRT1-FPJ", "LRT1-BAL", 19, 20)
        assertLrt1("LRT1-FPJ", "LRT1-MON", 20, 20)
        assertLrt1("LRT1-FPJ", "LRT1-5TH", 22, 25)
        assertLrt1("LRT1-FPJ", "LRT1-RPA", 23, 25)
        assertLrt1("LRT1-FPJ", "LRT1-ABA", 24, 25)
        assertLrt1("LRT1-FPJ", "LRT1-DJO", 30, 30)
        assertLrt1("LRT1-FPJ", "LRT1-EDS", 42, 45)
        assertLrt1("LRT1-FPJ", "LRT1-DRS", 52, 55)

        // Verify LRT-2 Recto -> Legarda (₱14 / ₱15) and Recto -> Antipolo (₱33 / ₱35)
        val lrt2Min = fares.first { it.originStationId == "LRT2-REC" && it.destinationStationId == "LRT2-LEG" }
        assertEquals(1_400L, lrt2Min.storedValueCentavos)
        assertEquals(1_500L, lrt2Min.sjtCentavos)
        val lrt2Max = fares.first { it.originStationId == "LRT2-REC" && it.destinationStationId == "LRT2-ANT" }
        assertEquals(3_300L, lrt2Max.storedValueCentavos)
        assertEquals(3_500L, lrt2Max.sjtCentavos)

        // Verify MRT-3 North Ave -> Taft Ave fare (₱28 / ₱28)
        val fullMrt3 = fares.first { it.originStationId == "MRT3-NAV" && it.destinationStationId == "MRT3-TAF" }
        assertEquals(2_800L, fullMrt3.storedValueCentavos)
        assertEquals(2_800L, fullMrt3.sjtCentavos)
    }

    @Test
    fun faresViewModel_abadSantosToFpjAndLiveCommuterToggle() = runTest {
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.REGULAR,
                defaultTicketMode = TicketMode.BEEP_CARD,
                onboardingCompleted = true,
            ),
        )
        val transitRepo = InMemoryTransitRepository()
        val vm = FaresViewModel(prefsRepo, transitRepo)
        advanceUntilIdle()

        vm.onSelectLine("LRT-1")
        vm.onSelectOriginStation("LRT1-ABA")
        advanceUntilIdle()

        val fpjRegularSv = vm.uiState.value.fareRows.first { it.destination.id == "LRT1-FPJ" }
        assertEquals(2_400L, fpjRegularSv.fareCentavos)
        assertEquals(2_400L, fpjRegularSv.storedValueFareCentavos)
        assertEquals(2_500L, fpjRegularSv.sjtFareCentavos)
        assertEquals(5, fpjRegularSv.stopCount)

        // Switch to Single Journey Ticket -> ₱25.00
        vm.onSelectTicketMode(TicketMode.SJT)
        advanceUntilIdle()
        val fpjRegularSjt = vm.uiState.value.fareRows.first { it.destination.id == "LRT1-FPJ" }
        assertEquals(2_500L, fpjRegularSjt.fareCentavos)

        // 1-tap toggle REGULAR -> 50% DISCOUNTED updates DataStore and recalculates all fares immediately
        vm.onToggleCommuterType()
        advanceUntilIdle()
        assertEquals(CommuterType.DISCOUNTED, prefsRepo.current.commuterType)
        val fpjDiscSjt = vm.uiState.value.fareRows.first { it.destination.id == "LRT1-FPJ" }
        assertEquals(1_250L, fpjDiscSjt.fareCentavos)
        assertEquals(1_200L, fpjDiscSjt.storedValueFareCentavos)
        assertEquals(1_250L, fpjDiscSjt.sjtFareCentavos)

        // Tapping any station row sets it as new Origin synchronously (< 100ms, Doherty Threshold)
        vm.onTapStationRow("LRT1-FPJ")
        assertEquals("LRT1-FPJ", vm.uiState.value.originStationId)
        val drsFromFpjDiscSjt = vm.uiState.value.fareRows.first { it.destination.id == "LRT1-DRS" }
        assertEquals(2_750L, drsFromFpjDiscSjt.fareCentavos) // 50% of ₱55.00 SJT
        assertEquals(24, drsFromFpjDiscSjt.stopCount)
    }

    @Test
    fun fareCalculator_resolvesOneStopBeforeDestinationInBothDirections() {
        val lrt1 = TransitOfflineSeedData.stations.filter { it.lineCode == "LRT-1" }
        val fpj = lrt1.first { it.id == "LRT1-FPJ" }
        val pitx = lrt1.first { it.id == "LRT1-PIT" }
        val mia = lrt1.first { it.id == "LRT1-MIA" }
        val drs = lrt1.first { it.id == "LRT1-DRS" }
        val nin = lrt1.first { it.id == "LRT1-NIN" }

        // Southbound FPJ -> PITX should alert at MIA Road (1 stop prior)
        assertEquals(mia.id, FareCalculator.resolveAlertTriggerStation(fpj, pitx, lrt1)?.id)

        // Northbound Dr. Santos -> PITX should alert at Ninoy Aquino Ave (1 stop prior)
        assertEquals(nin.id, FareCalculator.resolveAlertTriggerStation(drs, pitx, lrt1)?.id)

        // Discount math (50% off)
        assertEquals(1_400L, FareCalculator.applyDiscount(2_800L, CommuterType.DISCOUNTED))
        assertEquals(650L, FareCalculator.applyDiscount(1_300L, CommuterType.DISCOUNTED))
        assertEquals(2_800L, FareCalculator.applyDiscount(2_800L, CommuterType.REGULAR))
    }

    @Test
    fun rideViewModel_deductsBeepBalanceInBeepMode_andDoesNotDeductInSjtMode() = runTest {
        val card = BeepCardEntity(id = 1L, label = "Daily Beep", balanceCentavos = 10_000L)
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.REGULAR,
                defaultTicketMode = TicketMode.BEEP_CARD,
                activeBeepCardId = 1L,
                homeStationId = "MRT3-NAV",
                onboardingCompleted = true,
            ),
        )
        val cardRepo = FakeBeepCardRepository(listOf(card))
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = true)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        val taft = TransitOfflineSeedData.stations.first { it.id == "MRT3-TAF" }
        vm.onSelectDestination(taft)
        advanceUntilIdle()

        // MRT-3 North Ave -> Taft Ave = ₱28.00 (2800 centavos)
        assertEquals(2_800L, vm.uiState.value.resolvedFare?.finalFareCentavos)

        // Log Beep Card trip -> deducts ₱28.00 from ₱100.00 = ₱72.00
        vm.onLogTrip()
        advanceUntilIdle()

        assertEquals(7_200L, cardRepo.getCardById(1L)?.balanceCentavos)
        assertEquals(1, transitRepo.loggedTrips.size)
        assertEquals(TicketMode.BEEP_CARD.name, transitRepo.loggedTrips.last().ticketMode)

        // Switch to SJT + Discounted (50% off -> ₱14.00) -> logs trip without touching Beep balance
        vm.onToggleTicketMode(TicketMode.SJT)
        vm.onSelectCommuterType(CommuterType.DISCOUNTED)
        advanceUntilIdle()

        assertEquals(1_400L, vm.uiState.value.resolvedFare?.finalFareCentavos)
        vm.onLogTrip()
        advanceUntilIdle()

        assertEquals(7_200L, cardRepo.getCardById(1L)?.balanceCentavos)
        assertEquals(2, transitRepo.loggedTrips.size)
        assertEquals(TicketMode.SJT.name, transitRepo.loggedTrips.first().ticketMode)
        assertEquals(1_400L, transitRepo.loggedTrips.first().fareCentavos)
    }

    @Test
    fun rideViewModel_undoLoggedTrip_restoresBeepBalanceAndDeletesTripLog() = runTest {
        val card = BeepCardEntity(id = 1L, label = "Daily Beep", balanceCentavos = 10_000L)
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.DISCOUNTED,
                defaultTicketMode = TicketMode.BEEP_CARD,
                activeBeepCardId = 1L,
                homeStationId = "LRT1-FPJ",
                onboardingCompleted = true,
            ),
        )
        val cardRepo = FakeBeepCardRepository(listOf(card))
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = true)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        // FPJ -> Dr. Santos discounted SV = ₱26.00 (2600 centavos)
        assertEquals(2_600L, vm.uiState.value.resolvedFare?.finalFareCentavos)

        // Instant synchronous swap works without advancing coroutines
        vm.onSwapStations()
        assertEquals("LRT1-DRS", vm.uiState.value.originStationId)
        assertEquals("LRT1-FPJ", vm.uiState.value.destinationStationId)
        assertEquals(2_600L, vm.uiState.value.resolvedFare?.finalFareCentavos)

        // Swap back and log trip
        vm.onSwapStations()
        vm.onLogTrip()
        advanceUntilIdle()

        assertEquals(7_400L, cardRepo.getCardById(1L)?.balanceCentavos)
        assertEquals(1, transitRepo.loggedTrips.size)
        assertEquals(1, vm.uiState.value.recentTrips.size)
        val undoPayload = vm.uiState.value.snackbar?.undoPayload
        assertNotNull(undoPayload)
        assertEquals("Undo", vm.uiState.value.snackbar?.actionLabel)
        assertTrue(vm.uiState.value.snackbar?.showHistoryAction == true)
        assertEquals("Trip logged · ₱26.00", vm.uiState.value.snackbar?.message)

        // 1-tap commuter toggle recalculates fare synchronously (< 100ms)
        vm.onToggleCommuterType()
        assertEquals(CommuterType.REGULAR, vm.uiState.value.preferences.commuterType)
        assertEquals(5_200L, vm.uiState.value.resolvedFare?.finalFareCentavos)

        // Undo restores balance to ₱100.00 and removes trip log from history
        vm.onUndoLoggedTrip(undoPayload!!)
        advanceUntilIdle()

        assertEquals(10_000L, cardRepo.getCardById(1L)?.balanceCentavos)
        assertEquals(0, transitRepo.loggedTrips.size)
        assertEquals(0, vm.uiState.value.recentTrips.size)
    }

    @Test
    fun rideViewModel_lineSelectorAndCrossLineTransferRoutingAndSplitFare() = runTest {
        val card = BeepCardEntity(id = 1L, label = "Daily Beep", balanceCentavos = 20_000L)
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.REGULAR,
                defaultTicketMode = TicketMode.BEEP_CARD,
                activeBeepCardId = 1L,
                homeStationId = "LRT1-FPJ",
                onboardingCompleted = true,
            ),
        )
        val cardRepo = FakeBeepCardRepository(listOf(card))
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = true)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        // 1. Strict line filtering for FROM: LRT-1 (25), LRT-2 (13), MRT-3 (13)
        assertEquals("LRT-1", vm.uiState.value.selectedLineCode)
        assertEquals(25, vm.uiState.value.originLineStations.size)
        assertTrue(vm.uiState.value.originLineStations.all { it.lineCode == "LRT-1" })

        vm.onSelectLine("LRT-2")
        assertEquals("LRT-2", vm.uiState.value.selectedLineCode)
        assertEquals(13, vm.uiState.value.originLineStations.size)
        assertEquals("LRT-2", vm.uiState.value.originStation?.lineCode)
        assertEquals("LRT-2", vm.uiState.value.destinationStation?.lineCode)

        vm.onSelectLine("MRT-3")
        assertEquals("MRT-3", vm.uiState.value.selectedLineCode)
        assertEquals(13, vm.uiState.value.originLineStations.size)
        assertEquals("MRT-3", vm.uiState.value.originStation?.lineCode)
        assertEquals("MRT-3", vm.uiState.value.destinationStation?.lineCode)

        // 2. Select LRT-1 -> FPJ to MRT-3 Ayala (cross-line transfer via EDSA <-> Taft Avenue)
        vm.onSelectLine("LRT-1")
        val ayala = TransitOfflineSeedData.stations.first { it.id == "MRT3-AYA" }
        vm.onSelectDestination(ayala)

        val resolved = vm.uiState.value.resolvedFare
        assertNotNull(resolved)
        val transfer = resolved!!.transferBreakdown
        assertNotNull(transfer)
        assertEquals("EDSA ↔ Taft Avenue", transfer!!.hubName)
        assertEquals("Metropoint Mall connecting bridge", transfer.walkwayLandmark)
        assertEquals("LRT1-EDS", transfer.leg1TransferExit.id)
        assertEquals("MRT3-TAF", transfer.leg2TransferEntry.id)
        // LRT-1 FPJ -> EDSA (₱42.00) + MRT-3 Taft -> Ayala (₱16.00) = ₱58.00
        assertEquals(4_200L, transfer.leg1FareCentavos)
        assertEquals(1_600L, transfer.leg2FareCentavos)
        assertEquals(5_800L, resolved.finalFareCentavos)

        // 3. Log cross-line trip deducts combined totalFare and Undo restores exact amount
        vm.onLogTrip()
        advanceUntilIdle()
        assertEquals(14_200L, cardRepo.getCardById(1L)?.balanceCentavos)
        val undo = vm.uiState.value.snackbar?.undoPayload
        assertNotNull(undo)
        vm.onUndoLoggedTrip(undo!!)
        advanceUntilIdle()
        assertEquals(20_000L, cardRepo.getCardById(1L)?.balanceCentavos)

        // 4. Swap cross-line trip updates starting line pill to MRT-3
        vm.onSwapStations()
        assertEquals("MRT-3", vm.uiState.value.selectedLineCode)
        assertEquals("MRT3-AYA", vm.uiState.value.originStationId)
        assertEquals("LRT1-FPJ", vm.uiState.value.destinationStationId)
        assertEquals("Taft Avenue ↔ EDSA", vm.uiState.value.resolvedFare?.transferBreakdown?.hubName)

        // 5. LRT-1 -> LRT-2 (Doroteo Jose <-> Recto) & LRT-2 -> MRT-3 (Araneta Center–Cubao)
        vm.onSelectLine("LRT-1")
        val katipunan = TransitOfflineSeedData.stations.first { it.id == "LRT2-KAT" }
        vm.onSelectDestination(katipunan)
        val lrt1ToLrt2 = vm.uiState.value.resolvedFare?.transferBreakdown
        assertNotNull(lrt1ToLrt2)
        assertEquals("Doroteo Jose ↔ Recto", lrt1ToLrt2!!.hubName)
        assertEquals("Covered footbridge / street-level walkway", lrt1ToLrt2.walkwayLandmark)

        vm.onSelectLine("LRT-2")
        vm.onSelectDestination(ayala)
        val lrt2ToMrt3 = vm.uiState.value.resolvedFare?.transferBreakdown
        assertNotNull(lrt2ToMrt3)
        assertEquals("Araneta Center–Cubao", lrt2ToMrt3!!.hubName)
        assertEquals("Gateway Mall / Farmers Plaza walkway", lrt2ToMrt3.walkwayLandmark)
    }

    @Test
    fun rideViewModel_crossLineDiscountAppliesAcrossBothLegs_andHistoryActionsWork() = runTest {
        val card = BeepCardEntity(id = 1L, label = "Daily Beep", balanceCentavos = 20_000L)
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.REGULAR,
                defaultTicketMode = TicketMode.BEEP_CARD,
                activeBeepCardId = 1L,
                homeStationId = "LRT1-FPJ",
                onboardingCompleted = true,
            ),
        )
        val cardRepo = FakeBeepCardRepository(listOf(card))
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = true)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        // Cross-line LRT-1 FPJ -> MRT-3 Ayala: Regular Leg 1 ₱42 + Leg 2 ₱16 = ₱58
        val ayala = TransitOfflineSeedData.stations.first { it.id == "MRT3-AYA" }
        vm.onSelectDestination(ayala)
        assertEquals(5_800L, vm.uiState.value.resolvedFare?.finalFareCentavos)

        // Toggle to 50% Discount -> Leg 1 ₱21 + Leg 2 ₱8 = ₱29
        vm.onToggleCommuterType()
        val discounted = vm.uiState.value.resolvedFare
        assertNotNull(discounted)
        assertEquals(2_900L, discounted!!.finalFareCentavos)
        assertEquals(2_100L, discounted.transferBreakdown?.leg1FareCentavos)
        assertEquals(800L, discounted.transferBreakdown?.leg2FareCentavos)

        // Log cross-line trip, then switch away and tap history entry to reload route
        vm.onLogTrip()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.recentTrips.size)
        val loggedTrip = vm.uiState.value.recentTrips.first()

        vm.onSelectLine("LRT-2")
        assertEquals("LRT-2", vm.uiState.value.selectedLineCode)

        vm.onLoadTripFromHistory(loggedTrip)
        assertEquals("LRT-1", vm.uiState.value.selectedLineCode)
        assertEquals("LRT1-FPJ", vm.uiState.value.originStationId)
        assertEquals("MRT3-AYA", vm.uiState.value.destinationStationId)
        assertEquals("Route loaded", vm.uiState.value.snackbar?.message)

        // Log another trip, delete one, then clear all
        vm.onLogTrip()
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.recentTrips.size)

        vm.onDeleteTrip(loggedTrip.id)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.recentTrips.size)

        vm.onClearAllTrips()
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.recentTrips.size)
        assertEquals("Trip history cleared", vm.uiState.value.snackbar?.message)
    }

    @Test
    fun rideViewModel_routeFlowSteps_buildsSameLineAndCrossLineSequencesWithPreExitFlag() = runTest {
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                homeStationId = "LRT1-FPJ",
                onboardingCompleted = true,
            ),
        )
        val cardRepo = FakeBeepCardRepository()
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = true)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        // Same-line LRT-1 FPJ -> Dr. Santos: BoardOrigin + 23 IntermediateStops + ArriveDestination = 25 steps
        val sameLineSteps = vm.uiState.value.routeFlowSteps
        assertEquals(25, sameLineSteps.size)
        assertEquals("LRT1-FPJ", (sameLineSteps.first() as RouteFlowStep.BoardOrigin).station.id)
        val preExitSameLine = sameLineSteps[sameLineSteps.lastIndex - 1] as RouteFlowStep.IntermediateStop
        assertEquals("LRT1-NIN", preExitSameLine.station.id)
        assertTrue(preExitSameLine.isPreExitAlertStop)
        val arriveSameLine = sameLineSteps.last() as RouteFlowStep.ArriveDestination
        assertEquals("LRT1-DRS", arriveSameLine.station.id)
        assertEquals(24, arriveSameLine.totalStops)

        // Cross-line LRT-1 FPJ -> MRT-3 Ayala: includes LineTransfer (EDSA -> Taft) and pre-exit Magallanes
        val ayala = TransitOfflineSeedData.stations.first { it.id == "MRT3-AYA" }
        vm.onSelectDestination(ayala)
        val crossSteps = vm.uiState.value.routeFlowSteps
        assertEquals("LRT1-FPJ", (crossSteps.first() as RouteFlowStep.BoardOrigin).station.id)
        val transferStep = crossSteps.filterIsInstance<RouteFlowStep.LineTransfer>().single()
        assertEquals("LRT1-EDS", transferStep.fromStation.id)
        assertEquals("MRT3-TAF", transferStep.toStation.id)
        assertEquals("Metropoint Mall connecting bridge", transferStep.landmark)
        val preExitCross = crossSteps[crossSteps.lastIndex - 1] as RouteFlowStep.IntermediateStop
        assertEquals("MRT3-MAG", preExitCross.station.id)
        assertTrue(preExitCross.isPreExitAlertStop)
        val arriveCross = crossSteps.last() as RouteFlowStep.ArriveDestination
        assertEquals("MRT3-AYA", arriveCross.station.id)
        assertEquals(20, arriveCross.totalStops)
    }

    @Test
    fun rideViewModel_stopAlertRequestsPermissionWhenMissing_andArmsWhenGranted() = runTest {
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(homeStationId = "LRT1-FPJ", onboardingCompleted = true),
        )
        val cardRepo = FakeBeepCardRepository()
        val transitRepo = InMemoryTransitRepository()
        val alertController = FakeStopAlertController(permissionGranted = false)

        val vm = RideViewModel(prefsRepo, cardRepo, transitRepo, alertController)
        advanceUntilIdle()

        val pitx = TransitOfflineSeedData.stations.first { it.id == "LRT1-PIT" }
        vm.onSelectDestination(pitx)
        advanceUntilIdle()

        // Without permission -> inline prompt shown, alert not started
        vm.onStartStopAlertClicked()
        assertTrue(vm.uiState.value.needsLocationPermissionPrompt)
        assertFalse(alertController.state.value.isActive)

        // Grant permission -> arms stop alert 1 station ahead (MIA Road)
        alertController.permissionGranted = true
        vm.onLocationPermissionResult(true)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.needsLocationPermissionPrompt)
        assertTrue(alertController.state.value.isActive)
        assertEquals("LRT1-MIA", alertController.state.value.triggerStation?.id)
    }

    @Test
    fun gatesViewModel_filtersByLandmarksAndTransfers() = runTest {
        val transitRepo = InMemoryTransitRepository()
        val vm = GatesViewModel(transitRepo)
        advanceUntilIdle()

        assertEquals(51, vm.uiState.value.gateGuides.size)

        vm.onSearchQueryChange("WalterMart")
        assertTrue(vm.uiState.value.gateGuides.any { it.stationId == "LRT1-FPJ" })
        assertEquals("Formerly Roosevelt", vm.uiState.value.formerNamesByStationId["LRT1-FPJ"])

        vm.onSearchQueryChange("Roosevelt")
        assertTrue(vm.uiState.value.gateGuides.any { it.stationId == "LRT1-FPJ" })

        vm.onSearchQueryChange("One Ayala")
        assertTrue(vm.uiState.value.gateGuides.any { it.stationId == "MRT3-AYA" })

        vm.onSearchQueryChange("")
        vm.onSelectFilter(GateFilter.TRANSFERS)
        assertEquals(6, vm.uiState.value.gateGuides.size) // 3 interchanges x 2 stations
        assertEquals(3, vm.uiState.value.interchangeGuides.size)
        assertNotNull(vm.uiState.value.interchangeGuides.firstOrNull { it.id == "TRANSFER-CUBAO" })
    }

    @Test
    fun stationGeoCoordinates_matchAll51SeedStationsWithinMetroManilaBounds() {
        val stations = TransitOfflineSeedData.stations
        assertEquals(51, StationGeoCoordinates.byStationId.size)
        assertEquals(51, stations.size)
        stations.forEach { station ->
            val coord = StationGeoCoordinates.requireCoordinate(station.id)
            assertEquals(coord.latitude, station.latitude, 1e-6)
            assertEquals(coord.longitude, station.longitude, 1e-6)
            assertTrue("${station.id} lat in bounds", station.latitude in 14.475..14.668)
            assertTrue("${station.id} lon in bounds", station.longitude in 120.972..121.132)
        }
    }

    @Test
    fun faresViewModel_mapTapSelectionSupportsCrossLineRoutingAndRideHandoff() = runTest {
        val prefsRepo = FakeUserTransitPreferencesRepository(
            UserTransitPreferences(
                commuterType = CommuterType.REGULAR,
                defaultTicketMode = TicketMode.BEEP_CARD,
                onboardingCompleted = true,
            ),
        )
        val transitRepo = InMemoryTransitRepository()
        val faresVm = FaresViewModel(prefsRepo, transitRepo)
        val rideVm = RideViewModel(
            prefsRepo,
            FakeBeepCardRepository(),
            transitRepo,
            FakeStopAlertController(permissionGranted = true),
        )
        advanceUntilIdle()

        val fpj = TransitOfflineSeedData.stations.first { it.id == "LRT1-FPJ" }
        val ayala = TransitOfflineSeedData.stations.first { it.id == "MRT3-AYA" }
        val katipunan = TransitOfflineSeedData.stations.first { it.id == "LRT2-KAT" }

        // 1st Tap: sets Origin, clears Destination, updates top ORIGIN bar
        faresVm.onTapMapStation(fpj)
        assertEquals("LRT1-FPJ", faresVm.uiState.value.mapOriginStationId)
        assertEquals("LRT1-FPJ", faresVm.uiState.value.originStationId)
        assertEquals(null, faresVm.uiState.value.mapDestinationStationId)
        assertEquals(null, faresVm.uiState.value.resolvedMapFare)

        // 2nd Tap (cross-line): sets Destination and resolves exact 2-leg fare (₱42 + ₱16 = ₱58)
        faresVm.onTapMapStation(ayala)
        assertEquals("MRT3-AYA", faresVm.uiState.value.mapDestinationStationId)
        val resolved = faresVm.uiState.value.resolvedMapFare
        assertNotNull(resolved)
        assertEquals(5_800L, resolved!!.finalFareCentavos)
        assertEquals("EDSA ↔ Taft Avenue", resolved.transferBreakdown?.hubName)

        // Live 50% discount toggle updates map route fare immediately to ₱29.00
        faresVm.onToggleCommuterType()
        assertEquals(2_900L, faresVm.uiState.value.resolvedMapFare?.finalFareCentavos)

        // Handoff to RideViewModel loads exact cross-line Origin & Destination
        rideVm.onLoadRouteFromMap(
            originStationId = fpj.id,
            destinationStationId = ayala.id,
            ticketMode = TicketMode.SJT,
        )
        assertEquals("LRT-1", rideVm.uiState.value.selectedLineCode)
        assertEquals("LRT1-FPJ", rideVm.uiState.value.originStationId)
        assertEquals("MRT3-AYA", rideVm.uiState.value.destinationStationId)

        // 3rd Tap (when route already complete): starts a fresh Origin & clears Destination
        faresVm.onTapMapStation(katipunan)
        assertEquals("LRT2-KAT", faresVm.uiState.value.mapOriginStationId)
        assertEquals("LRT-2", faresVm.uiState.value.selectedLineCode)
        assertEquals(null, faresVm.uiState.value.mapDestinationStationId)

        // Clear resets map selection completely
        faresVm.onClearMapRoute()
        assertEquals(null, faresVm.uiState.value.mapOriginStationId)
        assertEquals(null, faresVm.uiState.value.mapDestinationStationId)
    }
}

private class InMemoryTransitRepository : TransitRepository {
    private val stations = TransitOfflineSeedData.stations
    private val fares = TransitOfflineSeedData.buildFareMatrix()
    private val gates = TransitOfflineSeedData.gateGuides
    private val tripsState = MutableStateFlow<List<TripLogEntity>>(emptyList())
    private var nextTripId = 1L

    val loggedTrips: List<TripLogEntity> get() = tripsState.value

    override suspend fun ensureSeeded() = Unit

    override fun observeAllStations(): Flow<List<StationEntity>> = flowOf(stations)

    override fun observeStationsByLine(lineCode: String): Flow<List<StationEntity>> =
        flowOf(stations.filter { it.lineCode == lineCode })

    override fun observeFaresFromOrigin(lineCode: String, originStationId: String): Flow<List<FareMatrixEntity>> =
        flowOf(fares.filter { it.lineCode == lineCode && it.originStationId == originStationId })

    override fun observeAllFares(): Flow<List<FareMatrixEntity>> = flowOf(fares)

    override fun observeAllGateGuides(): Flow<List<GateGuideEntity>> = flowOf(gates)

    override fun observeRecentTrips(limit: Int): Flow<List<TripLogEntity>> = tripsState

    override fun getInterchangeGuides(): List<InterchangeGuide> = TransitOfflineSeedData.interchangeGuides

    override suspend fun getAllStations(): List<StationEntity> = stations

    override suspend fun resolveFare(
        originStationId: String,
        destinationStationId: String,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? {
        val origin = stations.firstOrNull { it.id == originStationId } ?: return null
        val dest = stations.firstOrNull { it.id == destinationStationId } ?: return null
        if (origin.lineCode != dest.lineCode) return null
        val entry = fares.firstOrNull {
            it.originStationId == originStationId && it.destinationStationId == destinationStationId
        } ?: return null
        val base = FareCalculator.selectBaseCentavos(entry, ticketMode)
        val finalFare = FareCalculator.applyDiscount(base, commuterType)
        val lineStations = stations.filter { it.lineCode == origin.lineCode }
        return ResolvedTripFare(
            origin = origin,
            destination = dest,
            ticketMode = ticketMode,
            commuterType = commuterType,
            baseFareCentavos = base,
            finalFareCentavos = finalFare,
            stopCount = abs(dest.sequence - origin.sequence),
            lineSummary = origin.lineCode,
            transferNotes = emptyList(),
            alertTriggerStation = FareCalculator.resolveAlertTriggerStation(origin, dest, lineStations),
        )
    }

    override suspend fun logTrip(trip: TripLogEntity): Long {
        val saved = trip.copy(id = nextTripId++)
        tripsState.value = listOf(saved) + tripsState.value
        return saved.id
    }

    override suspend fun deleteTripById(tripId: Long) {
        tripsState.value = tripsState.value.filterNot { it.id == tripId }
    }

    override suspend fun clearAllTrips() {
        tripsState.value = emptyList()
    }
}

private class FakeStopAlertController(
    var permissionGranted: Boolean,
) : StopAlertController {
    private val _state = MutableStateFlow(StopAlertState())
    override val state: StateFlow<StopAlertState> = _state

    override fun hasLocationPermission(): Boolean = permissionGranted

    override fun startAlert(
        origin: StationEntity,
        destination: StationEntity,
        triggerStation: StationEntity,
    ): Boolean {
        if (!permissionGranted) return false
        _state.value = StopAlertState(
            isActive = true,
            originStation = origin,
            destinationStation = destination,
            triggerStation = triggerStation,
            statusMessage = "Alert armed at ${triggerStation.name}",
        )
        return true
    }

    override fun cancelAlert() {
        _state.value = StopAlertState()
    }
}
