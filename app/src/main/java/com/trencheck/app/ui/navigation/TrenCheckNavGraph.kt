package com.trencheck.app.ui.navigation

import android.os.SystemClock
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trencheck.app.TrenCheckContainer
import com.trencheck.app.ui.cards.CardsScreen
import com.trencheck.app.ui.cards.CardsViewModel
import com.trencheck.app.ui.components.AppTutorialOverlay
import com.trencheck.app.ui.components.TrenCheckFloatingNavBar
import com.trencheck.app.ui.components.TrenCheckTab
import com.trencheck.app.ui.fares.FaresScreen
import com.trencheck.app.ui.fares.FaresViewModel
import com.trencheck.app.ui.gates.GatesScreen
import com.trencheck.app.ui.gates.GatesViewModel
import com.trencheck.app.ui.ride.RideScreen
import com.trencheck.app.ui.ride.RideViewModel
import com.trencheck.app.ui.ride.TripHistoryScreen
import com.trencheck.app.ui.theme.TrenCheckColors
import kotlinx.coroutines.launch

private const val TAB_NAV_GUARD_WINDOW_MS = 220L
private const val TRIP_HISTORY_ROUTE = "trip_history"

private val TabSlideSpring = spring<IntOffset>(
    dampingRatio = 0.86f,
    stiffness = 380f,
)

private fun tabIndexForRoute(route: String?): Int = when (route) {
    TrenCheckTab.RIDE.route -> 0
    TrenCheckTab.FARES.route -> 1
    TrenCheckTab.GATES.route -> 2
    TrenCheckTab.CARDS.route -> 3
    else -> 0
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabSlideEnterTransition(): EnterTransition {
    val fromIndex = tabIndexForRoute(initialState.destination.route)
    val toIndex = tabIndexForRoute(targetState.destination.route)
    return if (toIndex >= fromIndex) {
        slideInHorizontally(animationSpec = TabSlideSpring) { fullWidth -> fullWidth } +
            fadeIn(animationSpec = tween(180))
    } else {
        slideInHorizontally(animationSpec = TabSlideSpring) { fullWidth -> -fullWidth } +
            fadeIn(animationSpec = tween(180))
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabSlideExitTransition(): ExitTransition {
    val fromIndex = tabIndexForRoute(initialState.destination.route)
    val toIndex = tabIndexForRoute(targetState.destination.route)
    return if (toIndex >= fromIndex) {
        slideOutHorizontally(animationSpec = TabSlideSpring) { fullWidth -> -fullWidth / 3 } +
            fadeOut(animationSpec = tween(160))
    } else {
        slideOutHorizontally(animationSpec = TabSlideSpring) { fullWidth -> fullWidth / 3 } +
            fadeOut(animationSpec = tween(160))
    }
}

@Composable
fun TrenCheckNavGraph(
    container: TrenCheckContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val rideViewModel: RideViewModel = viewModel(
        factory = RideViewModel.Factory(
            preferencesRepository = container.preferencesRepository,
            beepCardRepository = container.beepCardRepository,
            transitRepository = container.transitRepository,
            stopAlertController = container.stopAlertManager,
        ),
    )
    val faresViewModel: FaresViewModel = viewModel(
        factory = FaresViewModel.Factory(
            preferencesRepository = container.preferencesRepository,
            transitRepository = container.transitRepository,
        ),
    )
    val gatesViewModel: GatesViewModel = viewModel(
        factory = GatesViewModel.Factory(
            transitRepository = container.transitRepository,
        ),
    )
    val cardsViewModel: CardsViewModel = viewModel(
        factory = CardsViewModel.Factory(
            preferencesRepository = container.preferencesRepository,
            beepCardRepository = container.beepCardRepository,
            transitRepository = container.transitRepository,
            updateChecker = container.updateChecker,
            updateDownloader = container.updateDownloader,
        ),
    )

    val coroutineScope = rememberCoroutineScope()
    val preferences by container.preferencesRepository.preferences
        .collectAsStateWithLifecycle(initialValue = null)
    var replayTutorialRequested by remember { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentTab = TrenCheckTab.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    } ?: TrenCheckTab.RIDE

    // Navigation rapid-tap guard: ignore duplicate taps on current tab or while transition settles
    var lastNavigationUptimeMs by remember { mutableLongStateOf(0L) }
    val onSelectTab: (TrenCheckTab) -> Unit = { tab ->
        val activeRoute = navController.currentBackStackEntry?.destination?.route
        val nowMs = SystemClock.elapsedRealtime()
        if (activeRoute != tab.route && (nowMs - lastNavigationUptimeMs) >= TAB_NAV_GUARD_WINDOW_MS) {
            lastNavigationUptimeMs = nowMs
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val showTutorialOverlay = replayTutorialRequested ||
        (preferences?.onboardingCompleted == true && preferences?.tutorialCompleted == false)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack),
    ) {
        NavHost(
            navController = navController,
            startDestination = TrenCheckTab.RIDE.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { tabSlideEnterTransition() },
            exitTransition = { tabSlideExitTransition() },
            popEnterTransition = { tabSlideEnterTransition() },
            popExitTransition = { tabSlideExitTransition() },
        ) {
            composable(TrenCheckTab.RIDE.route) {
                RideScreen(
                    viewModel = rideViewModel,
                    onViewDestinationGate = { stationName ->
                        gatesViewModel.focusStationQuery(stationName)
                        onSelectTab(TrenCheckTab.GATES)
                    },
                    onOpenCardsSettings = {
                        onSelectTab(TrenCheckTab.CARDS)
                    },
                    onOpenTripHistory = {
                        navController.navigate(TRIP_HISTORY_ROUTE) {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(TRIP_HISTORY_ROUTE) {
                val rideUiState by rideViewModel.uiState.collectAsStateWithLifecycle()
                TripHistoryScreen(
                    trips = rideUiState.recentTrips,
                    onSelectTrip = { trip ->
                        rideViewModel.onLoadTripFromHistory(trip)
                        navController.popBackStack()
                    },
                    onDeleteTrip = rideViewModel::onDeleteTrip,
                    onClearAll = rideViewModel::onClearAllTrips,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(TrenCheckTab.FARES.route) {
                FaresScreen(
                    viewModel = faresViewModel,
                    onViewStationGate = { stationName ->
                        gatesViewModel.focusStationQuery(stationName)
                        onSelectTab(TrenCheckTab.GATES)
                    },
                    onOpenInRide = { originId, destinationId, ticketMode ->
                        rideViewModel.onLoadRouteFromMap(
                            originStationId = originId,
                            destinationStationId = destinationId,
                            ticketMode = ticketMode,
                        )
                        onSelectTab(TrenCheckTab.RIDE)
                    },
                )
            }
            composable(TrenCheckTab.GATES.route) {
                GatesScreen(viewModel = gatesViewModel)
            }
            composable(TrenCheckTab.CARDS.route) {
                CardsScreen(
                    viewModel = cardsViewModel,
                    onReplayTutorial = {
                        replayTutorialRequested = true
                    },
                )
            }
        }

        if (currentDestination?.route != TRIP_HISTORY_ROUTE) {
            TrenCheckFloatingNavBar(
                currentTab = currentTab,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        if (showTutorialOverlay) {
            AppTutorialOverlay(
                onFinished = {
                    replayTutorialRequested = false
                    coroutineScope.launch {
                        container.preferencesRepository.setTutorialCompleted(true)
                    }
                },
            )
        }
    }
}
