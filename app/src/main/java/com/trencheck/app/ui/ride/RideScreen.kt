package com.trencheck.app.ui.ride

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Vibration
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.domain.geofence.StopAlertState
import com.trencheck.app.ui.components.BalanceSyncModalSheet
import com.trencheck.app.ui.components.MonochromeOptionCard
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.StationPickerModalSheet
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.TrenCheckLogo
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors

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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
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
                top = 14.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Status Row: TrenCheckLogo + Wordmark + CommuterType pill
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
                        TrenCheckLogo(size = 34.dp, contentDescriptionText = "TrenCheck")
                        Text(
                            text = "TrenCheck",
                            style = MaterialTheme.typography.titleLarge,
                            color = TrenCheckColors.PureWhite,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(TrenCheckColors.CardSurface)
                            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                            .clickable { showCommuterTypeSheet = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = when (uiState.preferences.commuterType) {
                                CommuterType.REGULAR -> "REGULAR"
                                CommuterType.DISCOUNTED -> "DISCOUNTED 50%"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                }
            }

            // Active Stop Alert Tracking Banner (if active or triggered)
            if (uiState.stopAlertState.isActive || uiState.stopAlertState.alertTriggered) {
                item {
                    StopAlertActiveBanner(
                        alertState = uiState.stopAlertState,
                        onCancel = viewModel::onCancelStopAlert,
                    )
                }
            }

            // Inline Location Permission Request Banner (non-blocking)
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

            // Active Card / Ticket Status Card
            item {
                TicketStatusCard(
                    ticketMode = uiState.preferences.defaultTicketMode,
                    commuterType = uiState.preferences.commuterType,
                    activeCard = uiState.activeBeepCard,
                    onToggleTicketMode = viewModel::onToggleTicketMode,
                    onSyncBalance = { showBalanceSheet = true },
                    onAddCard = { showQuickAddCardSheet = true },
                )
            }

            // Trip Planner & Fare Resolver Card
            item {
                TripPlannerCard(
                    origin = uiState.originStation,
                    destination = uiState.destinationStation,
                    resolvedFare = uiState.resolvedFare,
                    onPickOrigin = { showOriginPicker = true },
                    onPickDestination = { showDestinationPicker = true },
                    onSwap = viewModel::onSwapStations,
                    onViewExitGate = {
                        uiState.destinationStation?.let { onViewDestinationGate(it.name) }
                    },
                )
            }

            // Primary & Secondary Action Buttons
            item {
                val resolved = uiState.resolvedFare
                val fareLabel = resolved?.let {
                    BeepCardEntity.formatPesoFromCentavos(it.finalFareCentavos)
                } ?: "₱0.00"

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val primaryCtaText = when (uiState.preferences.defaultTicketMode) {
                        TicketMode.BEEP_CARD -> "Log Trip & Deduct $fareLabel"
                        TicketMode.SJT -> "Log SJT Trip ($fareLabel)"
                    }

                    MonochromePrimaryButton(
                        text = primaryCtaText,
                        onClick = viewModel::onLogTrip,
                        enabled = uiState.canLogTrip,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedButton(
                        onClick = {
                            if (uiState.stopAlertState.isActive) {
                                viewModel.onCancelStopAlert()
                            } else {
                                viewModel.onStartStopAlertClicked()
                            }
                        },
                        enabled = uiState.canStartStopAlert || uiState.stopAlertState.isActive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = TrenCheckButtonShape,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (uiState.canStartStopAlert || uiState.stopAlertState.isActive) {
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
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.stopAlertState.isActive) {
                                "Cancel Stop Alert"
                            } else {
                                "Start Stop Alert"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Snackbar positioned above floating nav bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
                .padding(bottom = 92.dp),
        ) { data ->
            Snackbar(
                containerColor = TrenCheckColors.PureWhite,
                contentColor = TrenCheckColors.PureBlack,
                shape = TrenCheckButtonShape,
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureBlack,
                )
            }
        }
    }

    if (showOriginPicker) {
        StationPickerModalSheet(
            title = "Select Origin",
            stations = uiState.stations,
            selectedStationId = uiState.originStationId,
            onSelectStation = viewModel::onSelectOrigin,
            onDismiss = { showOriginPicker = false },
        )
    }

    if (showDestinationPicker) {
        StationPickerModalSheet(
            title = "Select Destination",
            stations = uiState.stations,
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
            onOpenAllSettings = {
                showCommuterTypeSheet = false
                onOpenCardsSettings()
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
}

@Composable
private fun TicketStatusCard(
    ticketMode: TicketMode,
    commuterType: CommuterType,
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
            .padding(16.dp),
    ) {
        // 1-tap TicketMode Segmented Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TrenCheckButtonShape)
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SegmentedToggleCell(
                label = "Beep Card",
                selected = ticketMode == TicketMode.BEEP_CARD,
                onClick = { onToggleTicketMode(TicketMode.BEEP_CARD) },
                modifier = Modifier.weight(1f),
            )
            SegmentedToggleCell(
                label = "SJT (No Card)",
                selected = ticketMode == TicketMode.SJT,
                onClick = { onToggleTicketMode(TicketMode.SJT) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (ticketMode) {
            TicketMode.BEEP_CARD -> {
                if (activeCard != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = activeCard.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = TrenCheckColors.SecondaryText,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeCard.formattedBalance(),
                                style = MaterialTheme.typography.displaySmall,
                                color = TrenCheckColors.PureWhite,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(TrenCheckButtonShape)
                                .background(TrenCheckColors.PureBlack)
                                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                                .clickable(onClick = onSyncBalance)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Sync / Adjust",
                                style = MaterialTheme.typography.labelMedium,
                                color = TrenCheckColors.PureWhite,
                            )
                        }
                    }

                    if (activeCard.isLowBalance) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TrenCheckButtonShape)
                                .background(TrenCheckColors.PureBlack)
                                .border(1.dp, TrenCheckColors.PureWhite, TrenCheckButtonShape)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "! Low balance (threshold ${BeepCardEntity.formatPesoFromCentavos(activeCard.lowBalanceThresholdCentavos)}). Reload before entering.",
                                style = MaterialTheme.typography.labelMedium,
                                color = TrenCheckColors.PureWhite,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No Beep Card Saved",
                                style = MaterialTheme.typography.titleSmall,
                                color = TrenCheckColors.PureWhite,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Add a card to deduct stored-value fares.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TrenCheckColors.SecondaryText,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Row(
                            modifier = Modifier
                                .clip(TrenCheckButtonShape)
                                .background(TrenCheckColors.PureWhite)
                                .clickable(onClick = onAddCard)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = TrenCheckColors.PureBlack,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add Beep Card",
                                style = MaterialTheme.typography.labelMedium,
                                color = TrenCheckColors.PureBlack,
                            )
                        }
                    }
                }
            }

            TicketMode.SJT -> {
                val rateLabel = when (commuterType) {
                    CommuterType.REGULAR -> "Regular"
                    CommuterType.DISCOUNTED -> "50% Discounted"
                }
                Text(
                    text = "Single Journey Ticket mode. Fares reflect $rateLabel teller rates. Card balance will not be deducted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrenCheckColors.SecondaryText,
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
) {
    Box(
        modifier = modifier
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        )
    }
}

@Composable
private fun TripPlannerCard(
    origin: StationEntity?,
    destination: StationEntity?,
    resolvedFare: com.trencheck.app.data.repository.ResolvedTripFare?,
    onPickOrigin: () -> Unit,
    onPickDestination: () -> Unit,
    onSwap: () -> Unit,
    onViewExitGate: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(16.dp),
    ) {
        Text(
            text = "TRIP PLANNER",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StationSelectorField(
                    label = "FROM",
                    station = origin,
                    onClick = onPickOrigin,
                )
                StationSelectorField(
                    label = "TO",
                    station = destination,
                    onClick = onPickDestination,
                )
            }

            IconButton(
                onClick = onSwap,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = "Swap origin and destination",
                    tint = TrenCheckColors.PureWhite,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
        Spacer(modifier = Modifier.height(14.dp))

        if (resolvedFare != null && resolvedFare.origin.id != resolvedFare.destination.id) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "${resolvedFare.lineSummary} · ${resolvedFare.stopCount} ${if (resolvedFare.stopCount == 1) "STOP" else "STOPS"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BeepCardEntity.formatPesoFromCentavos(resolvedFare.finalFareCentavos),
                        style = MaterialTheme.typography.displaySmall,
                        color = TrenCheckColors.PureWhite,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val modeTag = when (resolvedFare.ticketMode) {
                        TicketMode.BEEP_CARD -> "STORED VALUE"
                        TicketMode.SJT -> "SJT RATE"
                    }
                    MonochromeTag(text = modeTag)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Exit Gate →",
                        style = MaterialTheme.typography.labelLarge,
                        color = TrenCheckColors.PureWhite,
                        modifier = Modifier
                            .clickable(onClick = onViewExitGate)
                            .padding(vertical = 2.dp),
                    )
                }
            }

            if (resolvedFare.transferNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                resolvedFare.transferNotes.forEach { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }

            val trigger = resolvedFare.alertTriggerStation
            if (trigger != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (trigger.id == resolvedFare.destination.id) {
                        "Stop alert triggers approaching ${resolvedFare.destination.name}."
                    } else {
                        "Stop alert triggers at ${trigger.name} (1 stop ahead)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        } else {
            Text(
                text = "Select different origin and destination stations.",
                style = MaterialTheme.typography.bodyMedium,
                color = TrenCheckColors.SecondaryText,
            )
        }
    }
}

@Composable
private fun StationSelectorField(
    label: String,
    station: StationEntity?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckButtonShape)
            .background(TrenCheckColors.PureBlack)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = station?.name ?: "Select station",
                style = MaterialTheme.typography.titleSmall,
                color = TrenCheckColors.PureWhite,
            )
        }
        if (station != null) {
            MonochromeTag(text = "${station.lineCode} · ${station.code}")
        }
    }
}

@Composable
private fun StopAlertActiveBanner(
    alertState: StopAlertState,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.5.dp, TrenCheckColors.PureWhite, TrenCheckCardShape)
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
            ) {
                Icon(
                    imageVector = Icons.Rounded.Vibration,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (alertState.alertTriggered) "ALERT TRIGGERED" else "STOP ALERT ACTIVE",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Text(
                text = "Cancel Alert",
                style = MaterialTheme.typography.labelLarge,
                color = TrenCheckColors.PureBlack,
                modifier = Modifier
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.PureWhite)
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = alertState.statusMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = TrenCheckColors.PureWhite,
        )
        alertState.distanceToTriggerMeters?.let { meters ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Distance to alert station: ${meters}m",
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
        }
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
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Location Required for Stop Alert",
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Allow location access to detect when you reach 1 station before your stop. Fare lookup works offline without it.",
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
    onOpenAllSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TrenCheckColors.PureBlack,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Commuter Fare Type",
                style = MaterialTheme.typography.titleLarge,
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Manage Cards & Settings →",
                style = MaterialTheme.typography.labelLarge,
                color = TrenCheckColors.PureWhite,
                modifier = Modifier
                    .clickable(onClick = onOpenAllSettings)
                    .padding(vertical = 6.dp),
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
        containerColor = TrenCheckColors.PureBlack,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add Beep Card",
                style = MaterialTheme.typography.titleLarge,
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
                    focusedContainerColor = TrenCheckColors.CardSurface,
                    unfocusedContainerColor = TrenCheckColors.CardSurface,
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
                    focusedContainerColor = TrenCheckColors.CardSurface,
                    unfocusedContainerColor = TrenCheckColors.CardSurface,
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
