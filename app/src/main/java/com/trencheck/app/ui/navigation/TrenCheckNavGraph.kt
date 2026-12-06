package com.trencheck.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.trencheck.app.TrenCheckContainer
import com.trencheck.app.ui.cards.CardsScreen
import com.trencheck.app.ui.cards.CardsViewModel
import com.trencheck.app.ui.components.TrenCheckFloatingNavBar
import com.trencheck.app.ui.components.TrenCheckTab
import com.trencheck.app.ui.fares.FaresScreen
import com.trencheck.app.ui.fares.FaresViewModel
import com.trencheck.app.ui.gates.GatesScreen
import com.trencheck.app.ui.gates.GatesViewModel
import com.trencheck.app.ui.ride.RideScreen
import com.trencheck.app.ui.ride.RideViewModel
import com.trencheck.app.ui.theme.TrenCheckColors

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
        ),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentTab = TrenCheckTab.entries.firstOrNull { it.route == currentRoute } ?: TrenCheckTab.RIDE

    fun navigateToTab(tab: TrenCheckTab) {
        if (currentTab == tab) return
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack),
    ) {
        NavHost(
            navController = navController,
            startDestination = TrenCheckTab.RIDE.route,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(TrenCheckTab.RIDE.route) {
                RideScreen(
                    viewModel = rideViewModel,
                    onViewDestinationGate = { stationName ->
                        gatesViewModel.focusStationQuery(stationName)
                        navigateToTab(TrenCheckTab.GATES)
                    },
                    onOpenCardsSettings = {
                        navigateToTab(TrenCheckTab.CARDS)
                    },
                )
            }
            composable(TrenCheckTab.FARES.route) {
                FaresScreen(viewModel = faresViewModel)
            }
            composable(TrenCheckTab.GATES.route) {
                GatesScreen(viewModel = gatesViewModel)
            }
            composable(TrenCheckTab.CARDS.route) {
                CardsScreen(viewModel = cardsViewModel)
            }
        }

        TrenCheckFloatingNavBar(
            currentTab = currentTab,
            onSelectTab = ::navigateToTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
