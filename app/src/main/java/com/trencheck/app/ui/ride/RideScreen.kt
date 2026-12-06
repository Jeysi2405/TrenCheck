package com.trencheck.app.ui.ride

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.trencheck.app.ui.components.BalanceSyncModalSheet
import com.trencheck.app.ui.components.DestinationStationPickerSheet
import com.trencheck.app.ui.components.MonochromeOptionCard
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.OriginLineStationPickerSheet
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.TrenCheckLogo
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily

private val DisabledActionFill = Color(0xFF161616)
private val DisabledActionText = Color(0xFF666666)
private val ExitGateSurfaceColor = Color(0xFF1A1A1A)
private val ExitGateBorderColor = Color(0xFF404040)
private val TransferStripSurfaceColor = Color(0xFF0A0A0A)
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

    var showOriginPicker by remember { mutableStateOf(false) }
    var showDestinationPicker by remember { mutableStateOf(false) }
    var showBalanceSheet by remember { mutableStateOf(false) }
    var showCommuterTypeSheet by remember { mutableStateOf(false) }
    var showQuickAddCardSheet by remember { mutableStateOf(false) }
    var showRouteFlowSheet by remember { mutableStateOf(false) }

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
                top = 12.dp,
                bottom = 176.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Bar: Logo (28.dp) + TrenCheck (20.sp Urbanist Bold) + 48.dp CommuterType pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TrenCheckLogo(size = 28.dp, contentDescriptionText = "TrenCheck")
                        Text(
                            text = "TrenCheck",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                    }

                    // 48.dp minimum touch target (Fitts's Law) with clean single-layer pill
                    val commuterInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(
                                interactionSource = commuterInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = { showCommuterTypeSheet = true },
                            ),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TrenCheckColors.CardSurface,
                            border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
                        ) {
                            Text(
                                text = when (uiState.preferences.commuterType) {
                                    CommuterType.REGULAR -> "REGULAR ⇄"
                                    CommuterType.DISCOUNTED -> "50% DISC ⇄"
                                },
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.5.sp,
                                color = TrenCheckColors.PureWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Inline Location Permission Request Banner (non-blocking, only when needed)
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

            // Chunk 1: Payment & Card Strip
            item {
                TicketStatusStrip(
                    ticketMode = uiState.preferences.defaultTicketMode,
                    activeCard = uiState.activeBeepCard,
                    onToggleTicketMode = viewModel::onToggleTicketMode,
                    onSyncBalance = { showBalanceSheet = true },
                    onAddCard = { showQuickAddCardSheet = true },
                )
            }

            // Chunk 2: Starting Train Line Pill + Origin–Destination & Fare Card
            item {
                TripAndFareCard(
                    selectedLineCode = uiState.selectedLineCode,
                    origin = uiState.originStation,
                    destination = uiState.destinationStation,
                    resolvedFare = uiState.resolvedFare,
                    stopAlertState = uiState.stopAlertState,
                    onSelectLine = viewModel::onSelectLine,
                    onPickOrigin = { showOriginPicker = true },
                    onPickDestination = { showDestinationPicker = true },
                    onSwap = viewModel::onSwapStations,
                    onOpenRouteFlow = {
                        if (uiState.routeFlowSteps.isNotEmpty()) {
                            showRouteFlowSheet = true
                        }
                    },
                    onViewExitGate = {
                        uiState.destinationStation?.let { onViewDestinationGate(it.name) }
                    },
                    onCancelStopAlert = viewModel::onCancelStopAlert,
                )
            }
        }

        // Chunk 3: Pill Action Row anchored in lower thumb-reachable zone above 66.dp floating nav bar
        val resolved = uiState.resolvedFare
        val fareLabel = resolved?.let {
            BeepCardEntity.formatPesoFromCentavos(it.finalFareCentavos)
        } ?: "₱0.00"
        val needsBeepCard = uiState.preferences.defaultTicketMode == TicketMode.BEEP_CARD &&
            uiState.activeBeepCard == null
        val alertActive = uiState.stopAlertState.isActive
        val canToggleAlert = uiState.canStartStopAlert || alertActive
        val canLogEnabled = !needsBeepCard && uiState.canLogTrip

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        if (alertActive) {
                            viewModel.onCancelStopAlert()
                        } else {
                            viewModel.onStartStopAlertClicked()
                        }
                    },
                    enabled = canToggleAlert,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = CircleShape,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (canToggleAlert) {
                            TrenCheckColors.PureWhite
                        } else {
                            TrenCheckColors.HairlineBorder
                        },
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = TrenCheckColors.PureBlack,
                        contentColor = TrenCheckColors.PureWhite,
                        disabledContainerColor = TrenCheckColors.PureBlack,
                        disabledContentColor = TrenCheckColors.DisabledContent,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (alertActive) "Cancel Alert" else "Stop Alert",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        letterSpacing = 0.2.sp,
                        maxLines = 1,
                    )
                }

                // Hick's Law & Locality: never duplicate "+ Add Card" here; stay strictly trip-focused
                Button(
                    onClick = { viewModel.onLogTrip() },
                    enabled = canLogEnabled,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrenCheckColors.PureWhite,
                        contentColor = TrenCheckColors.PureBlack,
                        disabledContainerColor = DisabledActionFill,
                        disabledContentColor = DisabledActionText,
                    ),
                    border = if (!canLogEnabled) {
                        BorderStroke(1.dp, TrenCheckColors.HairlineBorder)
                    } else {
                        null
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Text(
                        text = if (needsBeepCard) "Add Card Above to Deduct" else "Log Trip · $fareLabel",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = if (needsBeepCard) FontWeight.Medium else FontWeight.Bold,
                        fontSize = if (needsBeepCard) 12.sp else 14.sp,
                        letterSpacing = 0.2.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // High-contrast monochrome Undo Snackbar positioned cleanly above primary action row & floating nav bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 158.dp),
        ) { data ->
            Snackbar(
                containerColor = TrenCheckColors.PureWhite,
                contentColor = TrenCheckColors.PureBlack,
                actionContentColor = TrenCheckColors.PureBlack,
                shape = TrenCheckButtonShape,
                action = data.visuals.actionLabel?.let { label ->
                    {
                        val undoInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(
                                    interactionSource = undoInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = { data.performAction() },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TrenCheckColors.PureBlack,
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.4.sp,
                                    color = TrenCheckColors.PureWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                },
            ) {
                Text(
                    text = data.visuals.message,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = TrenCheckColors.PureBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (showOriginPicker) {
        OriginLineStationPickerSheet(
            lineCode = uiState.selectedLineCode,
            stations = uiState.originLineStations,
            selectedStationId = uiState.originStationId,
            onSelectStation = viewModel::onSelectOrigin,
            onDismiss = { showOriginPicker = false },
        )
    }

    if (showDestinationPicker) {
        DestinationStationPickerSheet(
            activeLineCode = uiState.selectedLineCode,
            allStations = uiState.stations,
            selectedStationId = uiState.destinationStationId,
            onSelectStation = viewModel::onSelectDestination,
            onDismiss = { showDestinationPicker = false },
        )
    }

    val activeCard = uiState.activeBeepCard
    if (showBalanceSheet && activeCard != null) {
        BalanceSyncModalSheet(
            card = activeCard,
            onQuickReload = viewModel::onQuickReloadBalance,
            onSetExactBalance = viewModel::onSetExactBalance,
            onDismiss = { showBalanceSheet = false },
        )
    }

    if (showCommuterTypeSheet) {
        CommuterTypeQuickSheet(
            currentType = uiState.preferences.commuterType,
            onSelectType = { type ->
                viewModel.onSelectCommuterType(type)
                showCommuterTypeSheet = false
            },
            onDismiss = { showCommuterTypeSheet = false },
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

    val flowFare = uiState.resolvedFare
    if (showRouteFlowSheet && flowFare != null && uiState.routeFlowSteps.isNotEmpty()) {
        StationFlowSheet(
            origin = flowFare.origin,
            destination = flowFare.destination,
            totalStops = flowFare.stopCount,
            steps = uiState.routeFlowSteps,
            onDismiss = { showRouteFlowSheet = false },
        )
    }
}

@Composable
private fun TicketStatusStrip(
    ticketMode: TicketMode,
    activeCard: BeepCardEntity?,
    onToggleTicketMode: (TicketMode) -> Unit,
    onSyncBalance: () -> Unit,
    onAddCard: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(12.dp),
    ) {
        // 48.dp Concentric Pill Segmented Mode Switcher with 8.dp spacing (Fitts's Law)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SegmentedToggleCell(
                label = "Beep Card",
                selected = ticketMode == TicketMode.BEEP_CARD,
                onClick = { onToggleTicketMode(TicketMode.BEEP_CARD) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            SegmentedToggleCell(
                label = "SJT (No Card)",
                selected = ticketMode == TicketMode.SJT,
                onClick = { onToggleTicketMode(TicketMode.SJT) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (ticketMode) {
            TicketMode.BEEP_CARD -> {
                if (activeCard != null) {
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
                            color = TrenCheckColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = activeCard.formattedBalance(),
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                letterSpacing = (-0.5).sp,
                                color = TrenCheckColors.PureWhite,
                            )
                            val syncInteraction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clickable(
                                        interactionSource = syncInteraction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = onSyncBalance,
                                    ),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = ExitGateSurfaceColor,
                                    border = BorderStroke(1.dp, ExitGateBorderColor),
                                ) {
                                    Text(
                                        text = "Sync",
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.4.sp,
                                        color = TrenCheckColors.PureWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (activeCard.isLowBalance) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "! Low balance (≤ ${BeepCardEntity.formatPesoFromCentavos(activeCard.lowBalanceThresholdCentavos)}). Reload before entering.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = TrenCheckColors.PureWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TrenCheckButtonShape)
                                .background(TrenCheckColors.PureBlack)
                                .border(1.dp, TrenCheckColors.PureWhite, TrenCheckButtonShape)
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                } else {
                    // Law of Locality: "+ Add Card" lives exclusively here inside the card status strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "No Beep card linked",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TrenCheckColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val addCardInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(
                                    interactionSource = addCardInteraction,
                                    indication = null,
                                    role = Role.Button,
                                    onClick = onAddCard,
                                ),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TrenCheckColors.PureWhite,
                            ) {
                                Text(
                                    text = "+ Add Card",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.2.sp,
                                    color = TrenCheckColors.PureBlack,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            TicketMode.SJT -> {
                // Miller's Law: compact single-line SJT status row
                Text(
                    text = "SJT mode · Teller rate active (no card deduction)",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SegmentedToggleCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                fontFamily = UrbanistFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 0.2.sp,
                color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun TripAndFareCard(
    selectedLineCode: String,
    origin: StationEntity?,
    destination: StationEntity?,
    resolvedFare: ResolvedTripFare?,
    stopAlertState: StopAlertState,
    onSelectLine: (String) -> Unit,
    onPickOrigin: () -> Unit,
    onPickDestination: () -> Unit,
    onSwap: () -> Unit,
    onOpenRouteFlow: () -> Unit,
    onViewExitGate: () -> Unit,
    onCancelStopAlert: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(16.dp),
    ) {
        // 48.dp Pill-Rounded 3-Segment Starting Train Line Selector (LRT-1 | LRT-2 | MRT-3) with mini logos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RIDE_TRAIN_LINES.forEach { lineCode ->
                SegmentedToggleCell(
                    label = lineCode,
                    selected = selectedLineCode == lineCode,
                    onClick = { onSelectLine(lineCode) },
                    leadingIcon = {
                        TrainLineIcon(
                            lineCode = lineCode,
                            size = 20.dp,
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Non-overlapping FROM / TO rows (≥ 48.dp each) + 8.dp gap + 48.dp × 48.dp Swap button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BorderlessStationRow(
                    microLabel = "FROM",
                    station = origin,
                    onClick = onPickOrigin,
                )

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = TrenCheckColors.HairlineBorder,
                )
                Spacer(modifier = Modifier.height(4.dp))

                BorderlessStationRow(
                    microLabel = "TO",
                    station = destination,
                    onClick = onPickDestination,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onSwap,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = "Swap origin and destination",
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Compact Animated Route Flow Preview Strip (Miller's Law + Fitts's Law >= 48.dp)
        if (resolvedFare != null && resolvedFare.origin.id != resolvedFare.destination.id) {
            Spacer(modifier = Modifier.height(12.dp))
            RouteFlowPreviewStrip(
                resolvedFare = resolvedFare,
                onClick = onOpenRouteFlow,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
        Spacer(modifier = Modifier.height(14.dp))

        // Clean Fare Footer
        if (resolvedFare != null && resolvedFare.origin.id != resolvedFare.destination.id) {
            val transfer = resolvedFare.transferBreakdown
            val modeText = when (resolvedFare.ticketMode) {
                TicketMode.BEEP_CARD -> "Stored Value"
                TicketMode.SJT -> "Single Journey"
            }
            val stopsLabel = "${resolvedFare.stopCount} ${if (resolvedFare.stopCount == 1) "stop" else "stops"}"
            val fareSubtitle = if (transfer != null) {
                "2 trains · Transfer at ${transfer.hubName}"
            } else {
                "$stopsLabel · $modeText"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = BeepCardEntity.formatPesoFromCentavos(resolvedFare.finalFareCentavos),
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 40.sp,
                        letterSpacing = (-0.5).sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = fareSubtitle,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = TrenCheckColors.SecondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Clean single-layer Exit Gate pill wrapped in 48.dp × 48.dp touch area (no clipped/double border)
                val exitGateInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(
                            interactionSource = exitGateInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onViewExitGate,
                        ),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ExitGateSurfaceColor,
                        border = BorderStroke(1.dp, ExitGateBorderColor),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Exit Gate",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = TrenCheckColors.PureWhite,
                                maxLines = 1,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            // Monochrome 2-Leg Transfer Breakdown Strip (shown ONLY when cross-line)
            if (transfer != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TransferBreakdownStrip(breakdown = transfer)
            }
        } else {
            Text(
                text = "Select different origin and destination stations.",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = TrenCheckColors.SecondaryText,
            )
        }

        // Stop Alert Status Bar — ONLY rendered when active or triggered
        if (stopAlertState.isActive || stopAlertState.alertTriggered) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
            Spacer(modifier = Modifier.height(6.dp))

            val triggerName = stopAlertState.triggerStation?.name ?: "destination"
            val alertLine = if (stopAlertState.alertTriggered) {
                "Approaching $triggerName · Prepare to exit"
            } else {
                val distSuffix = stopAlertState.distanceToTriggerMeters?.let { " (${it}m)" }.orEmpty()
                "Alert active · 1 stop before: $triggerName$distSuffix"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = alertLine,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(onClick = onCancelStopAlert),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteFlowPreviewStrip(
    resolvedFare: ResolvedTripFare,
    onClick: () -> Unit,
) {
    val transfer = resolvedFare.transferBreakdown
    val stopsLabel = "${resolvedFare.stopCount} ${if (resolvedFare.stopCount == 1) "stop" else "stops"}"
    val conciseLabel = if (transfer != null) {
        val shortHub = when {
            transfer.hubName.contains("Taft") -> "EDSA ↔ Taft"
            transfer.hubName.contains("Cubao") -> "Cubao"
            else -> transfer.hubName
        }
        "$stopsLabel · Transfer at $shortHub"
    } else {
        "$stopsLabel · Direct ${resolvedFare.origin.lineCode}"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "route_preview_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_progress",
    )

    val stripShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(stripShape)
            .background(TransferStripSurfaceColor)
            .border(1.dp, TrenCheckColors.HairlineBorder, stripShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Horizontal animated monochrome transit track
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
            ) {
                val cy = size.height / 2f
                val startX = 6.dp.toPx()
                val endX = (size.width - 6.dp.toPx()).coerceAtLeast(startX + 1f)
                val trackLength = endX - startX
                val midX = startX + trackLength * 0.5f
                val pulseX = startX + trackLength * pulseProgress
                val strokePx = 2.dp.toPx()

                // Base track
                drawLine(
                    color = TrenCheckColors.HairlineBorder,
                    start = Offset(startX, cy),
                    end = Offset(endX, cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )

                // Illuminated trail behind pulse
                val trailStart = (pulseX - trackLength * 0.24f).coerceAtLeast(startX)
                drawLine(
                    color = TrenCheckColors.PureWhite.copy(alpha = 0.75f),
                    start = Offset(trailStart, cy),
                    end = Offset(pulseX, cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )

                // Glowing moving pulse dot
                drawCircle(
                    color = TrenCheckColors.PureWhite.copy(alpha = 0.28f),
                    radius = 7.dp.toPx(),
                    center = Offset(pulseX, cy),
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 3.2.dp.toPx(),
                    center = Offset(pulseX, cy),
                )

                // Origin solid white dot
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 3.8.dp.toPx(),
                    center = Offset(startX, cy),
                )

                // Hollow transfer ring at midpoint (only when cross-line)
                if (transfer != null) {
                    drawCircle(
                        color = TransferStripSurfaceColor,
                        radius = 4.5.dp.toPx(),
                        center = Offset(midX, cy),
                    )
                    drawCircle(
                        color = TrenCheckColors.PureWhite,
                        radius = 4.5.dp.toPx(),
                        center = Offset(midX, cy),
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }

                // Destination solid white target dot
                drawCircle(
                    color = TransferStripSurfaceColor,
                    radius = 5.dp.toPx(),
                    center = Offset(endX, cy),
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 5.dp.toPx(),
                    center = Offset(endX, cy),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 2.2.dp.toPx(),
                    center = Offset(endX, cy),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = conciseLabel,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = TrenCheckColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            shape = CircleShape,
            color = ExitGateSurfaceColor,
            border = BorderStroke(1.dp, ExitGateBorderColor),
        ) {
            Text(
                text = "Flow ▾",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = TrenCheckColors.PureWhite,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

@Composable
private fun TransferBreakdownStrip(
    breakdown: TransferRouteBreakdown,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(TransferStripSurfaceColor)
            .border(1.dp, TrenCheckColors.HairlineBorder, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                lineHeight = 16.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(breakdown.leg1FareCentavos),
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
            )
        }

        // Walk instruction
        Text(
            text = "↔ Transfer via ${breakdown.walkwayLandmark} to ${breakdown.leg2TransferEntry.lineCode} ${breakdown.leg2TransferEntry.name}",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TrenCheckColors.SecondaryText,
        )

        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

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
                lineHeight = 16.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(breakdown.leg2FareCentavos),
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BorderlessStationRow(
    microLabel: String,
    station: StationEntity?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(TrenCheckButtonShape)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (station != null) {
            TrainLineIcon(
                lineCode = station.lineCode,
                size = 28.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (station != null) "$microLabel · ${station.lineCode}" else microLabel,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.5.sp,
                color = TrenCheckColors.InactiveNavContent,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = station?.name ?: "Select station",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Jakob's Law: clear vector dropdown signifier for tappable station picker
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = TrenCheckColors.SecondaryText,
            modifier = Modifier.size(18.dp),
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
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.PureWhite, TrenCheckCardShape)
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
                modifier = Modifier.size(48.dp),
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
private fun CommuterTypeQuickSheet(
    currentType: CommuterType,
    onSelectType: (CommuterType) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Commuter Fare Type",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TrenCheckColors.PureWhite,
            )
            MonochromeOptionCard(
                title = "Regular",
                subtitle = "Standard stored-value and SJT fare.",
                badge = "100%",
                selected = currentType == CommuterType.REGULAR,
                onClick = { onSelectType(CommuterType.REGULAR) },
            )
            MonochromeOptionCard(
                title = "Discounted",
                subtitle = "Student, Senior Citizen, or PWD.",
                badge = "50% OFF",
                selected = currentType == CommuterType.DISCOUNTED,
                onClick = { onSelectType(CommuterType.DISCOUNTED) },
            )
        }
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
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add Beep Card",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TrenCheckColors.PureWhite,
            )
            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(24) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Card Label", color = TrenCheckColors.SecondaryText) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TrenCheckColors.PureWhite,
                    unfocusedTextColor = TrenCheckColors.PureWhite,
                    cursorColor = TrenCheckColors.PureWhite,
                    focusedContainerColor = TrenCheckColors.PureBlack,
                    unfocusedContainerColor = TrenCheckColors.PureBlack,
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
                shape = TrenCheckButtonShape,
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
                    focusedContainerColor = TrenCheckColors.PureBlack,
                    unfocusedContainerColor = TrenCheckColors.PureBlack,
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
