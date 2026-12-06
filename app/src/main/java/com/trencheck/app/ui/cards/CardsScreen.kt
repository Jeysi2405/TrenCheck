package com.trencheck.app.ui.cards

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.BalanceSyncModalSheet
import com.trencheck.app.ui.components.MonochromeOptionCard
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.StationPickerModalSheet
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CardsScreen(
    viewModel: CardsViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showHomeStationPicker by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<BeepCardEntity?>(null) }
    var syncingCard by remember { mutableStateOf<BeepCardEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Cards & Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = "Beep cards, commuter fare class, and trip history",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        }

        // Section 1: Commuter Profile
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "COMMUTER PROFILE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )

                MonochromeOptionCard(
                    title = "Regular",
                    subtitle = "Standard stored-value and SJT fare.",
                    badge = "100%",
                    selected = uiState.preferences.commuterType == CommuterType.REGULAR,
                    onClick = { viewModel.onSelectCommuterType(CommuterType.REGULAR) },
                )
                MonochromeOptionCard(
                    title = "Discounted",
                    subtitle = "Student, Senior Citizen, or PWD.",
                    badge = "50% OFF",
                    selected = uiState.preferences.commuterType == CommuterType.DISCOUNTED,
                    onClick = { viewModel.onSelectCommuterType(CommuterType.DISCOUNTED) },
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "DEFAULT TICKET MODE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckButtonShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ModeCell(
                        label = "Beep Card",
                        selected = uiState.preferences.defaultTicketMode == TicketMode.BEEP_CARD,
                        onClick = { viewModel.onSelectDefaultTicketMode(TicketMode.BEEP_CARD) },
                        modifier = Modifier.weight(1f),
                    )
                    ModeCell(
                        label = "SJT Only",
                        selected = uiState.preferences.defaultTicketMode == TicketMode.SJT,
                        onClick = { viewModel.onSelectDefaultTicketMode(TicketMode.SJT) },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Home Station Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .clickable { showHomeStationPicker = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HOME STATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = TrenCheckColors.SecondaryText,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        val home = uiState.homeStation
                        Text(
                            text = if (home != null) {
                                "${home.code} · ${home.name} (${home.lineCode})"
                            } else {
                                "Not set"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = TrenCheckColors.PureWhite,
                    )
                }
            }
        }

        // Section 2: Beep Card Manager
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BEEP CARDS (${uiState.cards.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )
                Row(
                    modifier = Modifier
                        .clip(TrenCheckButtonShape)
                        .background(TrenCheckColors.PureWhite)
                        .clickable { showAddCardSheet = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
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
                        text = "Add Card",
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.PureBlack,
                    )
                }
            }
        }

        if (uiState.cards.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "No Beep cards saved.",
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add one or more Beep cards to track balances and low-balance warnings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        } else {
            items(uiState.cards, key = { "card_${it.id}" }) { card ->
                val isActive = card.id == uiState.preferences.activeBeepCardId
                BeepCardManagerRow(
                    card = card,
                    isActive = isActive,
                    onSetActive = { viewModel.onSelectActiveCard(card.id) },
                    onReloadOrSync = { syncingCard = card },
                    onEdit = { editingCard = card },
                    onDelete = { viewModel.onDeleteCard(card.id) },
                )
            }
        }

        // Section 3: Recent Trip Logs
        item {
            Text(
                text = "RECENT TRIP LOGS (${uiState.recentTrips.size})",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
        }

        if (uiState.recentTrips.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "No trips logged yet.",
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Trips logged from the Ride tab appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        } else {
            items(uiState.recentTrips, key = { "trip_${it.id}" }) { trip ->
                TripLogRow(trip = trip)
            }
        }
    }

    if (showHomeStationPicker) {
        StationPickerModalSheet(
            title = "Select Home Station",
            stations = uiState.stations,
            selectedStationId = uiState.preferences.homeStationId,
            onSelectStation = viewModel::onSelectHomeStation,
            onDismiss = { showHomeStationPicker = false },
        )
    }

    if (showAddCardSheet) {
        CardEditorModalSheet(
            existingCard = null,
            onSaveNew = { label, balanceCentavos, thresholdCentavos, lastFour ->
                viewModel.onAddCard(label, balanceCentavos, thresholdCentavos, lastFour)
                showAddCardSheet = false
            },
            onSaveEdit = { _, _, _, _ -> },
            onDismiss = { showAddCardSheet = false },
        )
    }

    val cardBeingEdited = editingCard
    if (cardBeingEdited != null) {
        CardEditorModalSheet(
            existingCard = cardBeingEdited,
            onSaveNew = { _, _, _, _ -> },
            onSaveEdit = { card, label, thresholdCentavos, lastFour ->
                viewModel.onUpdateCardDetails(card, label, thresholdCentavos, lastFour)
                editingCard = null
            },
            onDismiss = { editingCard = null },
        )
    }

    val cardBeingSynced = syncingCard
    if (cardBeingSynced != null) {
        BalanceSyncModalSheet(
            card = cardBeingSynced,
            onQuickReload = { delta -> viewModel.onQuickReloadCard(cardBeingSynced.id, delta) },
            onSetExactBalance = { exact -> viewModel.onSetExactCardBalance(cardBeingSynced.id, exact) },
            onDismiss = { syncingCard = null },
        )
    }
}

@Composable
private fun ModeCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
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
private fun BeepCardManagerRow(
    card: BeepCardEntity,
    isActive: Boolean,
    onSetActive: () -> Unit,
    onReloadOrSync: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                shape = TrenCheckCardShape,
            )
            .clickable(onClick = onSetActive)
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
                Text(
                    text = card.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TrenCheckColors.PureWhite,
                )
                if (isActive) {
                    MonochromeTag(text = "ACTIVE", inverted = true)
                }
                if (!card.lastFourDigits.isNullOrBlank()) {
                    MonochromeTag(text = "•••• ${card.lastFourDigits}")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit card",
                        tint = TrenCheckColors.PureWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete card",
                        tint = TrenCheckColors.SecondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = card.formattedBalance(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = "Low-balance alert ≤ ${BeepCardEntity.formatPesoFromCentavos(card.lowBalanceThresholdCentavos)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }

            Row(
                modifier = Modifier
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .clickable(onClick = onReloadOrSync)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Reload / Sync",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
        }
    }
}

@Composable
private fun TripLogRow(trip: TripLogEntity) {
    val formattedDate = remember(trip.loggedAtEpochMillis) {
        SimpleDateFormat("MMM dd, hh:mm a", Locale.US).format(Date(trip.loggedAtEpochMillis))
    }
    val modeBadge = if (trip.ticketMode == TicketMode.BEEP_CARD.name) "BEEP" else "SJT"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${trip.originStationName} → ${trip.destinationStationName}",
                style = MaterialTheme.typography.titleSmall,
                color = TrenCheckColors.PureWhite,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(trip.fareCentavos),
                style = MaterialTheme.typography.titleMedium,
                color = TrenCheckColors.PureWhite,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$formattedDate · ${trip.lineSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (trip.commuterType == CommuterType.DISCOUNTED.name) {
                    MonochromeTag(text = "50% OFF")
                }
                MonochromeTag(text = modeBadge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardEditorModalSheet(
    existingCard: BeepCardEntity?,
    onSaveNew: (label: String, balanceCentavos: Long, thresholdCentavos: Long, lastFour: String?) -> Unit,
    onSaveEdit: (card: BeepCardEntity, label: String, thresholdCentavos: Long, lastFour: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by remember(existingCard?.id) { mutableStateOf(existingCard?.label ?: "Spare Beep") }
    var balanceText by remember(existingCard?.id) { mutableStateOf("100.00") }
    var thresholdText by remember(existingCard?.id) {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                (existingCard?.lowBalanceThresholdCentavos ?: BeepCardEntity.DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS) / 100.0,
            ),
        )
    }
    var lastFour by remember(existingCard?.id) { mutableStateOf(existingCard?.lastFourDigits ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TrenCheckColors.PureWhite,
        unfocusedTextColor = TrenCheckColors.PureWhite,
        cursorColor = TrenCheckColors.PureWhite,
        focusedContainerColor = TrenCheckColors.CardSurface,
        unfocusedContainerColor = TrenCheckColors.CardSurface,
        focusedBorderColor = TrenCheckColors.PureWhite,
        unfocusedBorderColor = TrenCheckColors.HairlineBorder,
    )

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existingCard == null) "Add Beep Card" else "Edit Beep Card",
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = TrenCheckColors.PureWhite,
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(24) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Card Label", color = TrenCheckColors.SecondaryText) },
                colors = fieldColors,
            )

            if (existingCard == null) {
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        balanceText = filterPesoText(it)
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = TrenCheckButtonShape,
                    label = { Text("Starting Balance", color = TrenCheckColors.SecondaryText) },
                    prefix = { Text("₱ ", color = TrenCheckColors.PureWhite) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    colors = fieldColors,
                )
            }

            OutlinedTextField(
                value = thresholdText,
                onValueChange = {
                    thresholdText = filterPesoText(it)
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Low-Balance Warning (₱)", color = TrenCheckColors.SecondaryText) },
                prefix = { Text("₱ ", color = TrenCheckColors.PureWhite) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = lastFour,
                onValueChange = {
                    lastFour = it.filter { ch -> ch.isDigit() }.take(4)
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Last 4 Digits (Optional)", color = TrenCheckColors.SecondaryText) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                colors = fieldColors,
            )

            if (errorText != null) {
                Text(
                    text = "! $errorText",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)

            MonochromePrimaryButton(
                text = if (existingCard == null) "Save Card" else "Save Changes",
                onClick = {
                    val threshold = parsePesoInputToCentavos(thresholdText)
                    if (threshold == null) {
                        errorText = "Enter a valid low-balance threshold."
                        return@MonochromePrimaryButton
                    }
                    if (lastFour.isNotEmpty() && lastFour.length != 4) {
                        errorText = "Last 4 digits must be 4 numbers or blank."
                        return@MonochromePrimaryButton
                    }
                    if (existingCard == null) {
                        val bal = parsePesoInputToCentavos(balanceText)
                        if (bal == null) {
                            errorText = "Enter a valid starting balance (₱0.00 - ₱10,000.00)."
                            return@MonochromePrimaryButton
                        }
                        onSaveNew(label, bal, threshold, lastFour)
                    } else {
                        onSaveEdit(existingCard, label, threshold, lastFour)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
