package com.trencheck.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.MonochromeOutlinedButton
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.OnboardingStepProgressBar
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.TrenCheckColors

@Composable
fun OnboardingFlowScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentStep != OnboardingStep.WELCOME && !uiState.isSaving) {
        viewModel.onBack()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        OnboardingHeader(
            step = uiState.currentStep,
            showSkip = uiState.currentStep == OnboardingStep.BEEP_CARD ||
                uiState.currentStep == OnboardingStep.HOME_STATION,
            enabled = !uiState.isSaving,
            onSkip = {
                when (uiState.currentStep) {
                    OnboardingStep.BEEP_CARD -> viewModel.onSkipBeepCard()
                    OnboardingStep.HOME_STATION -> viewModel.onFinishOnboarding(skipHomeStation = true)
                    else -> Unit
                }
            },
        )

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = uiState.currentStep,
                transitionSpec = {
                    val forward = targetState.stepNumber >= initialState.stepNumber
                    if (forward) {
                        (slideInHorizontally { it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 6 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 6 } + fadeOut())
                    }
                },
                label = "onboarding_step_transition",
            ) { step ->
                when (step) {
                    OnboardingStep.WELCOME -> OnboardingWelcomeStep()
                    OnboardingStep.FARE_AND_TICKET -> OnboardingFareTicketStep(
                        commuterType = uiState.commuterType,
                        ticketMode = uiState.defaultTicketMode,
                        onSelectCommuterType = viewModel::onSelectCommuterType,
                        onSelectTicketMode = viewModel::onSelectTicketMode,
                    )
                    OnboardingStep.BEEP_CARD -> OnboardingBeepCardStep(
                        ticketMode = uiState.defaultTicketMode,
                        cardLabel = uiState.cardLabel,
                        balanceInput = uiState.balanceInput,
                        lowBalanceThresholdCentavos = uiState.lowBalanceThresholdCentavos,
                        lastFourDigitsInput = uiState.lastFourDigitsInput,
                        errorMessage = uiState.beepCardError,
                        onCardLabelChange = viewModel::onCardLabelChange,
                        onBalanceInputChange = viewModel::onBalanceInputChange,
                        onQuickBalanceSelected = viewModel::onQuickBalanceSelected,
                        onLowBalanceThresholdSelected = viewModel::onLowBalanceThresholdSelected,
                        onLastFourDigitsChange = viewModel::onLastFourDigitsChange,
                    )
                    OnboardingStep.HOME_STATION -> OnboardingHomeStationStep(
                        selectedLineFilter = uiState.selectedLineFilter,
                        searchQuery = uiState.stationSearchQuery,
                        stations = uiState.filteredStations,
                        selectedStationId = uiState.selectedHomeStationId,
                        saveError = uiState.saveError,
                        onLineFilterSelected = viewModel::onLineFilterSelected,
                        onSearchQueryChange = viewModel::onStationSearchQueryChange,
                        onStationSelected = viewModel::onHomeStationSelected,
                    )
                }
            }
        }

        OnboardingFooter(
            uiState = uiState,
            onBack = viewModel::onBack,
            onPrimaryAction = {
                when (uiState.currentStep) {
                    OnboardingStep.WELCOME -> viewModel.onContinueFromWelcome()
                    OnboardingStep.FARE_AND_TICKET -> viewModel.onContinueFromFareAndTicket()
                    OnboardingStep.BEEP_CARD -> viewModel.onContinueFromBeepCard()
                    OnboardingStep.HOME_STATION -> viewModel.onFinishOnboarding(skipHomeStation = false)
                }
            },
        )
    }
}

@Composable
private fun OnboardingHeader(
    step: OnboardingStep,
    showSkip: Boolean,
    enabled: Boolean,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "STEP ${step.stepNumber} OF ${OnboardingStep.TOTAL_STEPS}",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
            if (showSkip) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) TrenCheckColors.PureWhite else TrenCheckColors.DisabledContent,
                    modifier = Modifier
                        .clickable(enabled = enabled, onClick = onSkip)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OnboardingStepProgressBar(
            currentStep = step.stepNumber,
            totalSteps = OnboardingStep.TOTAL_STEPS,
        )
    }
}

@Composable
private fun OnboardingFooter(
    uiState: OnboardingUiState,
    onBack: () -> Unit,
    onPrimaryAction: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)

        if (uiState.currentStep == OnboardingStep.HOME_STATION && uiState.selectedHomeStation != null) {
            val station = uiState.selectedHomeStation
            if (station != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TrenCheckColors.CardSurface)
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TrainLineIcon(line = station.line, size = 20.dp)
                        Text(
                            text = "HOME: ${station.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                    Text(
                        text = station.line.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (uiState.currentStep != OnboardingStep.WELCOME) {
                MonochromeOutlinedButton(
                    text = "Back",
                    onClick = onBack,
                    enabled = !uiState.isSaving,
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            val primaryLabel = when (uiState.currentStep) {
                OnboardingStep.WELCOME -> "Set Up"
                OnboardingStep.FARE_AND_TICKET -> "Continue"
                OnboardingStep.BEEP_CARD -> when {
                    uiState.balanceInput.isNotBlank() -> "Save & Continue"
                    uiState.defaultTicketMode == TicketMode.SJT -> "Continue"
                    else -> "Skip for Now"
                }
                OnboardingStep.HOME_STATION -> when {
                    uiState.isSaving -> "Saving..."
                    uiState.selectedHomeStationId != null -> "Finish Setup"
                    else -> "Finish Without Home"
                }
            }

            MonochromePrimaryButton(
                text = primaryLabel,
                onClick = onPrimaryAction,
                enabled = !uiState.isSaving,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
