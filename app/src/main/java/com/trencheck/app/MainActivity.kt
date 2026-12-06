package com.trencheck.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.ui.navigation.TrenCheckNavGraph
import com.trencheck.app.ui.onboarding.OnboardingFlowScreen
import com.trencheck.app.ui.onboarding.OnboardingViewModel
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK),
        )

        val container = (application as TrenCheckApplication).container

        setContent {
            TrenCheckTheme {
                TrenCheckAppRoot(container = container)
            }
        }
    }
}

@Composable
private fun TrenCheckAppRoot(container: TrenCheckContainer) {
    val preferences: UserTransitPreferences? by container.preferencesRepository.preferences
        .collectAsStateWithLifecycle(initialValue = null)

    val currentPrefs = preferences
    when {
        currentPrefs == null -> {
            // Pure black initial frame while DataStore loads
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TrenCheckColors.PureBlack),
            )
        }
        !currentPrefs.onboardingCompleted -> {
            val onboardingViewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.Factory(
                    preferencesRepository = container.preferencesRepository,
                    beepCardRepository = container.beepCardRepository,
                ),
            )
            OnboardingFlowScreen(viewModel = onboardingViewModel)
        }
        else -> {
            TrenCheckNavGraph(container = container)
        }
    }
}
