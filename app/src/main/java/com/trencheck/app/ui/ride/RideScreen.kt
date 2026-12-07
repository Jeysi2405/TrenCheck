package com.trencheck.app.ui.ride

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.data.repository.TransferRouteBreakdown
import com.trencheck.app.domain.geofence.StopAlertState
import com.trencheck.app.ui.components.DestinationStationPickerSheet
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeSheetCloseButton
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.OriginLineStationPickerSheet
import com.trencheck.app.ui.components.SlidingPillSegmentedControl
import com.trencheck.app.ui.components.SlidingSegmentOption
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckLogo
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.RailGlassPalette
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.frostedWhiteGlass
import com.trencheck.app.ui.theme.railGlassCard
import com.trencheck.app.ui.theme.railTransferGlassCard
import com.trencheck.app.ui.theme.rememberAnimatedRailGlassPalette
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable
import kotlinx.coroutines.delay

private val RideCardShape = RoundedCornerShape(20.dp)
private val TripGlassCardShape = RoundedCornerShape(24.dp)
private val TransferBreakdownShape = RoundedCornerShape(14.dp)
private val DisabledGlassActionText = Color(0xFF737373)
private val RecessedGlassTrackSurface = Color(0xB807080B)
private val RecessedGlassTrackBorder = Color(0x24FFFFFF)
private val DeepTrackSurfaceColor = Color(0xFF0A0A0A)
private val RIDE_TRAIN_LINES = listOf("LRT-1", "LRT-2", "MRT-3")

@Composable
fun RideScreen(
    viewModel: RideViewModel,
    onViewDestinationGate: (String) -> Unit,
    onOpenCardsSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val activeLineGlassPalette = rememberAnimatedRailGlassPalette(uiState.selectedLineCode)

    var showOriginPicker by remember { mutableStateOf(false) }
    var showDestinationPicker by remember { mutableStateOf(false) }
    var showBalanceSheet by remember { mutableStateOf(false) }
    var showQuickAddCardSheet by remember { mutableStateOf(false) }
    var showTripHistorySheet by remember { mutableStateOf(false) }

    // Brief 450ms "✓ Logged" confirmation inside the Log Trip button
    var logConfirmPulseId by remember { mutableIntStateOf(0) }
    var showLoggedCheck by remember { mutableStateOf(false) }
    LaunchedEffect(logConfirmPulseId) {
        if (logConfirmPulseId > 0) {
            showLoggedCheck = true
            delay(450L)
            showLoggedCheck = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(uiState.snackbar?.id) {
        val snack = uiState.snackbar ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(
            message = snack.message,
            actionLabel = snack.actionLabel,
            duration = if (snack.undoPayload != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed && snack.undoPayload != null) {
            viewModel.onUndoLoggedTrip(snack.undoPayload)
        } else {
            viewModel.onSnackbarDismissed()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = 160.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Compact Header Bar (48.dp height): Logo + TrenCheck on left, History button alone on right
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TrenCheckLogo(size = 26.dp, contentDescriptionText = "TrenCheck")
                        Text(
                            text = "TrenCheck",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .tactileClickable(role = Role.Button) {
                                showTripHistorySheet = true
                            },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .smokedDarkGlass(shape = CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Trip History",
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Inline Location Permission Request Banner (only when needed)
            if (uiState.needsLocationPermissionPrompt) {
                item {
                    LocationPermissionInlineBanner(
                        onAllow = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                ),
                            )
                        },
                        onDismiss = viewModel::onDismissLocationPrompt,
                    )
                }
            }

            // 2. Slim Payment & Beep Card Strip
            item {
                TicketStatusStrip(
                    ticketMode = uiState.preferences.defaultTicketMode,
                    activeCard = uiState.activeBeepCard,
                    onToggleTicketMode = viewModel::onToggleTicketMode,
                    onSyncBalance = { showBalanceSheet = true },
                    onAddCard = { showQuickAddCardSheet = true },
                )
            }

            // 3. Uncluttered Trip & Fare Card (Single-Line & Cross-Line + Active Stop Alert)
            item {
                TripAndFareCard(
                    selectedLineCode = uiState.selectedLineCode,
                    glassPalette = activeLineGlassPalette,
                    commuterType = uiState.preferences.commuterType,
                    origin = uiState.originStation,
                    destination = uiState.destinationStation,
                    resolvedFare = uiState.resolvedFare,
                    stopAlertState = uiState.stopAlertState,
                    originPickerOpen = showOriginPicker,
                    destinationPickerOpen = showDestinationPicker,
                    onSelectLine = viewModel::onSelectLine,
                    onToggleCommuterType = viewModel::onToggleCommuterType,
                    onPickOrigin = { showOriginPicker = true },
                    onPickDestination = { showDestinationPicker = true },
                    onSwap = viewModel::onSwapStations,
                    onViewExitGate = {
                        uiState.destinationStation?.let { onViewDestinationGate(it.name) }
                    },
                )
            }
        }

        // 4. Bottom Action Buttons anchored above 66.dp floating nav bar with clear HCI visual hierarchy
        val resolved = uiState.resolvedFare
        val fareLabel = resolved?.let {
            BeepCardEntity.formatPesoFromCentavos(it.finalFareCentavos)
        } ?: "₱0.00"
        val needsBeepCard = uiState.preferences.defaultTicketMode == TicketMode.BEEP_CARD &&
            uiState.activeBeepCard == null
        val alertActive = uiState.stopAlertState.isActive || uiState.stopAlertState.alertTriggered
        val canToggleAlert = uiState.canStartStopAlert || alertActive
        val canLogEnabled = !needsBeepCard && uiState.canLogTrip

        val alertInteraction = remember { MutableInteractionSource() }
        val alertPressed by alertInteraction.collectIsPressedAsState()
        val alertScale by animateFloatAsState(
            targetValue = if (alertPressed && canToggleAlert) 0.96f else 1.0f,
            animationSpec = TrenCheckMotion.TactileBounceSpring,
            label = "stop_alert_scale",
        )
        val alertBorderStart by animateColorAsState(
            targetValue = when {
                alertActive -> TrenCheckColors.PureWhite
                canToggleAlert -> Color(0x59FFFFFF)
                else -> Color(0x26FFFFFF)
            },
            animationSpec = tween(200),
            label = "stop_alert_border_start",
        )
        val alertBorderEnd by animateColorAsState(
            targetValue = when {
                alertActive -> TrenCheckColors.PureWhite
                canToggleAlert -> Color(0x1AFFFFFF)
                else -> Color(0x0DFFFFFF)
            },
            animationSpec = tween(200),
            label = "stop_alert_border_end",
        )
        val alertBorderWidth by animateDpAsState(
            targetValue = when {
                alertActive -> 1.5.dp
                canToggleAlert -> 1.25.dp
                else -> 1.dp
            },
            animationSpec = tween(200),
            label = "stop_alert_border_width",
        )
        val alertContentColor = if (canToggleAlert) TrenCheckColors.PureWhite else DisabledGlassActionText

        val logInteraction = remember { MutableInteractionSource() }
        val logPressed by logInteraction.collectIsPressedAsState()
        val logScale by animateFloatAsState(
            targetValue = if (logPressed && canLogEnabled) 0.96f else 1.0f,
            animationSpec = TrenCheckMotion.TactileBounceSpring,
            label = "log_trip_scale",
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 92.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Secondary CTA (weight 0.95f): Stop Alert / Cancel Alert (Smoked Dark Glass)
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(50.dp)
                        .graphicsLayer {
                            scaleX = alertScale
                            scaleY = alertScale
                        }
                        .smokedDarkGlass(
                            shape = CircleShape,
                            isDisabled = !canToggleAlert,
                            borderStart = alertBorderStart,
                            borderEnd = alertBorderEnd,
                            borderWidth = alertBorderWidth,
                        )
                        .clickable(
                            enabled = canToggleAlert,
                            interactionSource = alertInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (alertActive) {
                                    viewModel.onCancelStopAlert()
                                } else {
                                    viewModel.onStartStopAlertClicked()
                                }
                            },
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        StopAlertPulsingIcon(
                            isActive = alertActive,
                            tint = alertContentColor,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (alertActive) "Cancel Alert" else "Stop Alert",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.2.sp,
                            color = alertContentColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                // Primary CTA (weight 1.35f): Log Trip · ₱XX.XX (Frosted White Crystal Glass / Disabled Smoked Dark Glass)
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .height(50.dp)
                        .graphicsLayer {
                            scaleX = logScale
                            scaleY = logScale
                        }
                        .then(
                            if (canLogEnabled) {
                                Modifier.frostedWhiteGlass(shape = CircleShape)
                            } else {
                                Modifier.smokedDarkGlass(shape = CircleShape, isDisabled = true)
                            },
                        )
                        .clickable(
                            enabled = canLogEnabled,
                            interactionSource = logInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                logConfirmPulseId++
                                viewModel.onLogTrip()
                            },
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = showLoggedCheck && canLogEnabled,
                        transitionSpec = {
                            fadeIn(tween(140)) togetherWith fadeOut(tween(100))
                        },
                        label = "log_trip_check_confirm",
                    ) { isConfirmed ->
                        if (isConfirmed) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = TrenCheckColors.PureBlack,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Logged",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    letterSpacing = 0.2.sp,
                                    color = TrenCheckColors.PureBlack,
                                    maxLines = 1,
                                )
                            }
                        } else {
                            Text(
                                text = if (needsBeepCard) "Link Beep Card" else "Log Trip · $fareLabel",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = if (canLogEnabled) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                letterSpacing = 0.2.sp,
                                color = if (canLogEnabled) TrenCheckColors.PureBlack else DisabledGlassActionText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Monochrome Undo + History Snackbar above bottom action row
        val activeSnackbarMeta = uiState.snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 154.dp),
        ) { data ->
            val showHistory = activeSnackbarMeta?.showHistoryAction == true
            val actionLabel = data.visuals.actionLabel
            Snackbar(
                containerColor = TrenCheckColors.PureWhite,
                contentColor = TrenCheckColors.PureBlack,
                actionContentColor = TrenCheckColors.PureBlack,
                shape = CircleShape,
                action = if (actionLabel != null || showHistory) {
                    {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (actionLabel != null) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .tactileClickable(role = Role.Button) {
                                            data.performAction()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = TrenCheckColors.PureBlack,
                                    ) {
                                        Text(
                                            text = actionLabel,
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.3.sp,
                                            color = TrenCheckColors.PureWhite,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                            if (showHistory) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .tactileClickable(role = Role.Button) {
                                            data.dismiss()
                                            showTripHistorySheet = true
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = TrenCheckColors.PureWhite,
                                        border = BorderStroke(1.dp, TrenCheckColors.PureBlack),
                                    ) {
                                        Text(
                                            text = "History",
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            letterSpacing = 0.3.sp,
                                            color = TrenCheckColors.PureBlack,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    null
                },
            ) {
                Text(
                    text = data.visuals.message,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TrenCheckColors.PureBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    // Modal Bottom Sheets
    if (showOriginPicker) {
        OriginLineStationPickerSheet(
            lineCode = uiState.selectedLineCode,
            stations = uiState.originLineStations,
            selectedStationId = uiState.originStationId,
            onSelectStation = viewModel::onSelectOrigin,
            onDismiss = { showOriginPicker = false },
            glassPalette = activeLineGlassPalette,
        )
    }

    if (showDestinationPicker) {
        DestinationStationPickerSheet(
            activeLineCode = uiState.selectedLineCode,
            allStations = uiState.stations,
            selectedStationId = uiState.destinationStationId,
            onSelectStation = viewModel::onSelectDestination,
            onDismiss = { showDestinationPicker = false },
            glassPalette = activeLineGlassPalette,
        )
    }

    val activeCard = uiState.activeBeepCard
    if (showBalanceSheet && activeCard != null) {
        SyncBalanceSheet(
            card = activeCard,
            onSaveBalance = viewModel::onSetExactBalance,
            onDismiss = { showBalanceSheet = false },
        )
    }

    if (showQuickAddCardSheet) {
        QuickAddBeepCardSheet(
            onSave = { label, centavos ->
                viewModel.onAddQuickBeepCard(label, centavos)
                showQuickAddCardSheet = false
            },
            onDismiss = { showQuickAddCardSheet = false },
        )
    }

    if (showTripHistorySheet) {
        TripHistorySheet(
            trips = uiState.recentTrips,
            onSelectTrip = viewModel::onLoadTripFromHistory,
            onDeleteTrip = viewModel::onDeleteTrip,
            onClearAll = viewModel::onClearAllTrips,
            onDismiss = { showTripHistorySheet = false },
        )
    }
}

@Composable
private fun StopAlertPulsingIcon(
    isActive: Boolean,
    tint: Color = TrenCheckColors.PureWhite,
) {
    Box(
        modifier = Modifier.size(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isActive) {
            val infiniteTransition = rememberInfiniteTransition(label = "stop_alert_radar")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.35f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "radar_scale",
            )
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.6f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "radar_alpha",
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
                    .border(1.5.dp, TrenCheckColors.PureWhite, CircleShape),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Vibration,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun PulsingAlertStatusDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "status_dot_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(TrenCheckColors.PureWhite),
    )
}

@Composable
private fun TicketStatusStrip(
    ticketMode: TicketMode,
    activeCard: BeepCardEntity?,
    onToggleTicketMode: (TicketMode) -> Unit,
    onSyncBalance: () -> Unit,
    onAddCard: () -> Unit,
) {
    val modeOptions = remember {
        listOf(
            SlidingSegmentOption(label = "Beep Card"),
            SlidingSegmentOption(label = "SJT (No Card)"),
        )
    }

    val isBeepMode = ticketMode == TicketMode.BEEP_CARD

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = RideCardShape)
            .animateContentSize(animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f))
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 12.dp,
                // Preserve 12.dp visual bottom padding when a 48.dp touch target wraps a 28.dp pill (10.dp built-in bottom touch padding)
                bottom = if (isBeepMode) 2.dp else 12.dp,
            ),
    ) {
        // Top Row: Compact 38.dp CircleShape recessed glass segmented switcher (Beep Card | SJT (No Card))
        SlidingPillSegmentedControl(
            options = modeOptions,
            selectedIndex = if (isBeepMode) 0 else 1,
            onSelect = { idx ->
                onToggleTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
            },
            modifier = Modifier.fillMaxWidth(),
            height = 38.dp,
            trackColor = RecessedGlassTrackSurface,
            trackBorderColor = RecessedGlassTrackBorder,
            selectedTextColor = TrenCheckColors.PureBlack,
            unselectedTextColor = RailGlassColors.SecondaryText,
            useFrostedWhiteThumb = true,
            cellSpacing = 6.dp,
            fontSizeSp = 12,
        )

        when (ticketMode) {
            TicketMode.BEEP_CARD -> {
                if (activeCard != null) {
                    // Bottom Status Row: ~8.dp visual top margin above 28.dp pill inside 48.dp touch target
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeCard.label,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = RailGlassColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AnimatedContent(
                                targetState = activeCard.balanceCentavos,
                                transitionSpec = {
                                    TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
                                },
                                label = "ride_beep_balance_roll",
                            ) { centavos ->
                                Text(
                                    text = BeepCardEntity.formatPesoFromCentavos(centavos),
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    letterSpacing = (-0.3).sp,
                                    color = TrenCheckColors.PureWhite,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .tactileClickable(role = Role.Button, onClick = onSyncBalance),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(28.dp)
                                        .smokedDarkGlass(shape = CircleShape)
                                        .padding(horizontal = 11.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Sync",
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.2.sp,
                                        color = TrenCheckColors.PureWhite,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = activeCard.isLowBalance,
                        enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                        exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
                    ) {
                        Text(
                            text = "! Low balance (≤ ${BeepCardEntity.formatPesoFromCentavos(activeCard.lowBalanceThresholdCentavos)}) · Reload before entering",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(CircleShape)
                                .background(RecessedGlassTrackSurface)
                                .border(1.dp, RecessedGlassTrackBorder, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "No Beep card linked",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = RailGlassColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .tactileClickable(role = Role.Button, onClick = onAddCard),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .frostedWhiteGlass(shape = CircleShape)
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "+ Add Card",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.2.sp,
                                    color = TrenCheckColors.PureBlack,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            TicketMode.SJT -> {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SJT mode · Teller rate active (no card deduction)",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = RailGlassColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TripAndFareCard(
    selectedLineCode: String,
    glassPalette: RailGlassPalette,
    commuterType: CommuterType,
    origin: StationEntity?,
    destination: StationEntity?,
    resolvedFare: ResolvedTripFare?,
    stopAlertState: StopAlertState,
    originPickerOpen: Boolean,
    destinationPickerOpen: Boolean,
    onSelectLine: (String) -> Unit,
    onToggleCommuterType: () -> Unit,
    onPickOrigin: () -> Unit,
    onPickDestination: () -> Unit,
    onSwap: () -> Unit,
    onViewExitGate: () -> Unit,
) {
    val lineOptions = remember {
        RIDE_TRAIN_LINES.map { code ->
            SlidingSegmentOption(
                label = code,
                leadingIcon = { TrainLineIcon(lineCode = code, size = 18.dp) },
            )
        }
    }
    val selectedLineIndex = RIDE_TRAIN_LINES.indexOf(selectedLineCode).coerceAtLeast(0)

    var swapRotationTarget by remember { mutableFloatStateOf(0f) }
    val swapRotation by animateFloatAsState(
        targetValue = swapRotationTarget,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "swap_icon_rotation",
    )

    var discountFlipTarget by remember { mutableFloatStateOf(0f) }
    val discountFlip by animateFloatAsState(
        targetValue = discountFlipTarget,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "discount_arrow_flip",
    )

    var lastTransfer by remember { mutableStateOf<TransferRouteBreakdown?>(null) }
    val currentTransfer = resolvedFare?.transferBreakdown
    if (currentTransfer != null) {
        lastTransfer = currentTransfer
    }
    val isCrossLine = origin != null && destination != null && origin.lineCode != destination.lineCode

    val innerSpecularBorder = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                glassPalette.specularBorderStart.copy(alpha = 0.65f),
                glassPalette.innerBorder,
            ),
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .railGlassCard(palette = glassPalette, shape = TripGlassCardShape)
            .padding(14.dp),
    ) {
        // 1. Train Line Pill Row (44.dp, CircleShape, tinted inner glass track, frosted white active pill)
        SlidingPillSegmentedControl(
            options = lineOptions,
            selectedIndex = selectedLineIndex,
            onSelect = { idx -> onSelectLine(RIDE_TRAIN_LINES[idx]) },
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp,
            trackColor = glassPalette.innerSurface,
            trackBorderColor = glassPalette.innerBorder,
            selectedTextColor = glassPalette.activePillText,
            unselectedTextColor = RailGlassColors.SecondaryText,
            useFrostedWhiteThumb = true,
            cellSpacing = 6.dp,
            fontSizeSp = 12,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Full-Width FROM & TO Rows with Divider-Anchored Circular Swap (⇅) Overlay
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                BorderlessStationRow(
                    microLabel = "FROM",
                    station = origin,
                    isPickerOpen = originPickerOpen,
                    onClick = onPickOrigin,
                    contentPadding = PaddingValues(top = 2.dp, bottom = 12.dp),
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = glassPalette.innerBorder,
                )

                BorderlessStationRow(
                    microLabel = "TO",
                    station = destination,
                    isPickerOpen = destinationPickerOpen,
                    onClick = onPickDestination,
                    contentPadding = PaddingValues(top = 12.dp, bottom = 2.dp),
                )
            }

            // 36.dp circular Swap button anchored directly on the right end of the divider line
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .tactileClickable(role = Role.Button) {
                        swapRotationTarget += 180f
                        onSwap()
                    },
                contentAlignment = Alignment.CenterEnd,
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = glassPalette.innerSurface,
                    border = innerSpecularBorder,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Swap origin and destination",
                            tint = RailGlassColors.PrimaryText,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = swapRotation },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = glassPalette.innerBorder)
        Spacer(modifier = Modifier.height(8.dp))

        // 3. Unified Fare + Discount Pill & Exit Gate Row + Compact Cross-Line Breakdown
        if (resolvedFare != null && resolvedFare.origin.id != resolvedFare.destination.id) {
            val modeText = when (resolvedFare.ticketMode) {
                TicketMode.BEEP_CARD -> "Stored Value"
                TicketMode.SJT -> "Single Journey"
            }
            val stopsLabel = "${resolvedFare.stopCount} ${if (resolvedFare.stopCount == 1) "stop" else "stops"}"
            val fareSubtitle = if (isCrossLine) {
                "$stopsLabel · 2 trains"
            } else {
                "$stopsLabel · $modeText"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    AnimatedContent(
                        targetState = resolvedFare.finalFareCentavos,
                        transitionSpec = {
                            TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
                        },
                        label = "ride_fare_roll",
                    ) { centavos ->
                        Text(
                            text = BeepCardEntity.formatPesoFromCentavos(centavos),
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            lineHeight = 36.sp,
                            letterSpacing = (-0.6).sp,
                            color = RailGlassColors.PrimaryText,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    // Always-visible REGULAR ⇄ / 50% DISC ⇄ pill (30.dp height inside 48.dp touch target)
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .tactileClickable(role = Role.Button) {
                                discountFlipTarget += 180f
                                onToggleCommuterType()
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Surface(
                            modifier = Modifier
                                .height(30.dp)
                                .animateContentSize(
                                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
                                ),
                            shape = CircleShape,
                            color = glassPalette.innerSurface,
                            border = innerSpecularBorder,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = when (commuterType) {
                                        CommuterType.REGULAR -> "REGULAR"
                                        CommuterType.DISCOUNTED -> "50% DISC"
                                    },
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.2.sp,
                                    color = RailGlassColors.PrimaryText,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = "⇄",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = RailGlassColors.PrimaryText,
                                    modifier = Modifier.graphicsLayer {
                                        rotationY = discountFlip
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Exit Gate → pill aligned to the right edge
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .tactileClickable(role = Role.Button, onClick = onViewExitGate),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = glassPalette.innerSurface,
                        border = innerSpecularBorder,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Exit Gate",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = RailGlassColors.PrimaryText,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = RailGlassColors.PrimaryText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Text(
                text = fareSubtitle,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = RailGlassColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Compact Cross-Line 2-Leg Transfer Breakdown Card
            AnimatedVisibility(
                visible = isCrossLine && currentTransfer != null,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(130)),
            ) {
                lastTransfer?.let { breakdown ->
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        TransferBreakdownStrip(breakdown = breakdown)
                    }
                }
            }
        } else {
            Text(
                text = "Select different origin and destination stations.",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = RailGlassColors.SecondaryText,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }

        // 4. Active Stop Alert Status Row (Single Cancel Control — no redundant Cancel inside card)
        AnimatedVisibility(
            visible = stopAlertState.isActive || stopAlertState.alertTriggered,
            enter = expandVertically(tween(200)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            Column {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(thickness = 1.dp, color = glassPalette.innerBorder)
                Spacer(modifier = Modifier.height(10.dp))

                val triggerName = stopAlertState.triggerStation?.name ?: "destination"
                val alertLine = if (stopAlertState.alertTriggered) {
                    "Approaching $triggerName · Prepare to exit"
                } else {
                    "Alert active · 1 stop before: $triggerName"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PulsingAlertStatusDot()
                    Text(
                        text = alertLine,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = RailGlassColors.PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TransferBreakdownStrip(
    breakdown: TransferRouteBreakdown,
) {
    val originPalette = rememberAnimatedRailGlassPalette(breakdown.leg1Origin.lineCode)
    val destinationPalette = rememberAnimatedRailGlassPalette(breakdown.leg2Destination.lineCode)
    val blendedDividerColor = lerp(originPalette.innerBorder, destinationPalette.innerBorder, 0.5f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .railTransferGlassCard(
                originPalette = originPalette,
                destinationPalette = destinationPalette,
                shape = TransferBreakdownShape,
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Leg 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${breakdown.leg1Origin.lineCode} ${breakdown.leg1Origin.name} → ${breakdown.leg1TransferExit.name}",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = RailGlassColors.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(breakdown.leg1FareCentavos),
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = RailGlassColors.PrimaryText,
                maxLines = 1,
                softWrap = false,
            )
        }

        // Walkway landmark
        Text(
            text = "↔ Walk via ${breakdown.walkwayLandmark}",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = RailGlassColors.SecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        HorizontalDivider(thickness = 1.dp, color = blendedDividerColor)

        // Leg 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${breakdown.leg2TransferEntry.lineCode} ${breakdown.leg2TransferEntry.name} → ${breakdown.leg2Destination.name}",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = RailGlassColors.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(breakdown.leg2FareCentavos),
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = RailGlassColors.PrimaryText,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun BorderlessStationRow(
    microLabel: String,
    station: StationEntity?,
    isPickerOpen: Boolean,
    onClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val rowScale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "station_row_scale",
    )
    val chevronOffsetY by animateFloatAsState(
        targetValue = if (isPressed || isPickerOpen) 3.0f else 0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "station_chevron_nudge",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .clip(TrenCheckButtonShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = station,
            transitionSpec = { TrenCheckMotion.contentTransitionSpec() },
            label = "station_row_cross_slide_$microLabel",
            modifier = Modifier.weight(1f),
        ) { targetStation ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (targetStation != null) {
                    TrainLineIcon(
                        lineCode = targetStation.lineCode,
                        size = 28.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (targetStation != null) "$microLabel · ${targetStation.lineCode}" else microLabel,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.5.sp,
                        color = RailGlassColors.MicroLabelText,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = targetStation?.name ?: "Select station",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = RailGlassColors.PrimaryText,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = RailGlassColors.MicroLabelText,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { translationY = chevronOffsetY },
        )
    }
}

@Composable
private fun LocationPermissionInlineBanner(
    onAllow: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = RideCardShape)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Location Required for Stop Alert",
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Allow location access to vibrate 1 station before your stop. Fare lookup works offline without it.",
            style = MaterialTheme.typography.bodySmall,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(10.dp))
        MonochromePrimaryButton(
            text = "Allow Location",
            onClick = onAllow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAddBeepCardSheet(
    onSave: (String, Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by remember { mutableStateOf("Daily Beep") }
    var balance by remember { mutableStateOf("100.00") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Add Beep Card",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.weight(1f),
                )
                MonochromeSheetCloseButton(onClick = onDismiss)
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(24) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = CircleShape,
                label = { Text("Card Label", color = TrenCheckColors.SecondaryText) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TrenCheckColors.PureWhite,
                    unfocusedTextColor = TrenCheckColors.PureWhite,
                    cursorColor = TrenCheckColors.PureWhite,
                    focusedContainerColor = DeepTrackSurfaceColor,
                    unfocusedContainerColor = DeepTrackSurfaceColor,
                    focusedBorderColor = TrenCheckColors.PureWhite,
                    unfocusedBorderColor = TrenCheckColors.HairlineBorder,
                ),
            )
            OutlinedTextField(
                value = balance,
                onValueChange = {
                    balance = filterPesoText(it)
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = CircleShape,
                label = { Text("Current Balance", color = TrenCheckColors.SecondaryText) },
                prefix = { Text("₱ ", color = TrenCheckColors.PureWhite) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TrenCheckColors.PureWhite,
                    unfocusedTextColor = TrenCheckColors.PureWhite,
                    cursorColor = TrenCheckColors.PureWhite,
                    focusedContainerColor = DeepTrackSurfaceColor,
                    unfocusedContainerColor = DeepTrackSurfaceColor,
                    focusedBorderColor = TrenCheckColors.PureWhite,
                    unfocusedBorderColor = TrenCheckColors.HairlineBorder,
                ),
            )
            if (error != null) {
                Text(
                    text = "! $error",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                )
            }
            MonochromePrimaryButton(
                text = "Save Beep Card",
                onClick = {
                    val centavos = parsePesoInputToCentavos(balance)
                    if (centavos == null) {
                        error = "Enter an amount from ₱0.00 to ₱10,000.00."
                    } else {
                        onSave(label, centavos)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
