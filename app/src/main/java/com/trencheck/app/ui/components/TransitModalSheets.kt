package com.trencheck.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import java.util.Locale

private val LINE_FILTERS = listOf(null, "LRT-1", "LRT-2", "MRT-3")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationPickerModalSheet(
    title: String,
    stations: List<StationEntity>,
    selectedStationId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedLine by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(stations, selectedLine, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        stations.filter { station ->
            val matchesLine = selectedLine == null || station.lineCode == selectedLine
            if (!matchesLine) return@filter false
            if (query.isEmpty()) return@filter true
            station.name.lowercase(Locale.ROOT).contains(query) ||
                station.code.lowercase(Locale.ROOT).contains(query) ||
                station.lineCode.lowercase(Locale.ROOT).contains(query) ||
                (station.segmentNote?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                (station.transferNote?.lowercase(Locale.ROOT)?.contains(query) == true)
        }
    }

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
                .fillMaxHeight(0.84f)
                .background(TrenCheckColors.PureBlack)
                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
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

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(40) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = TrenCheckColors.SecondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = "Search station or code",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TrenCheckColors.SecondaryText,
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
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

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LINE_FILTERS.forEach { lineCode ->
                    val label = lineCode ?: "ALL"
                    MonochromeChip(
                        label = label,
                        selected = selectedLine == lineCode,
                        onClick = { selectedLine = lineCode },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(filtered, key = { it.id }) { station ->
                    val isSelected = station.id == selectedStationId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TrenCheckCardShape)
                            .background(TrenCheckColors.CardSurface)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                                shape = TrenCheckCardShape,
                            )
                            .clickable {
                                onSelectStation(station)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.width(56.dp)) {
                            Text(
                                text = station.code,
                                style = MaterialTheme.typography.titleMedium,
                                color = TrenCheckColors.PureWhite,
                            )
                            MonochromeTag(text = station.lineCode, inverted = isSelected)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TrenCheckColors.PureWhite,
                            )
                            val note = station.transferNote ?: station.segmentNote
                            if (note != null) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TrenCheckColors.SecondaryText,
                                )
                            }
                        }
                        MonochromeCheckIndicator(selected = isSelected)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceSyncModalSheet(
    card: BeepCardEntity,
    onQuickReload: (Long) -> Unit,
    onSetExactBalance: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var balanceText by remember(card.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", card.balancePesos))
    }
    var errorText by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Sync / Reload Balance",
                        style = MaterialTheme.typography.titleLarge,
                        color = TrenCheckColors.PureWhite,
                    )
                    Text(
                        text = "${card.label} · Current: ${card.formattedBalance()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = TrenCheckColors.PureWhite,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "QUICK RELOAD",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(50, 100, 200, 500).forEach { pesos ->
                    MonochromeChip(
                        label = "+₱$pesos",
                        selected = false,
                        onClick = {
                            onQuickReload(pesos * 100L)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "SET EXACT TURNSTILE BALANCE",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = balanceText,
                onValueChange = { raw ->
                    balanceText = filterPesoText(raw)
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                textStyle = MaterialTheme.typography.headlineSmall,
                prefix = {
                    Text(
                        text = "₱ ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                },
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

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "! $errorText",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            MonochromePrimaryButton(
                text = "Save Balance",
                onClick = {
                    val centavos = parsePesoInputToCentavos(balanceText)
                    if (centavos == null) {
                        errorText = "Enter an amount from ₱0.00 to ₱10,000.00."
                    } else {
                        onSetExactBalance(centavos)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

fun filterPesoText(raw: String): String {
    return buildString {
        var dotSeen = false
        var decimals = 0
        for (ch in raw) {
            when {
                ch.isDigit() -> {
                    if (!dotSeen || decimals < 2) {
                        append(ch)
                        if (dotSeen) decimals++
                    }
                }
                ch == '.' && !dotSeen -> {
                    dotSeen = true
                    append(ch)
                }
            }
        }
    }.take(8)
}
