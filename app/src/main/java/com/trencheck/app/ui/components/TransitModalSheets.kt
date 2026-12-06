package com.trencheck.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable
import java.util.Locale

private val LINE_FILTERS = listOf(null, "LRT-1", "LRT-2", "MRT-3")

@Composable
fun CompactSheetSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(TrenCheckButtonShape)
            .background(TrenCheckColors.PureBlack)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = TrenCheckColors.SecondaryText,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = TrenCheckColors.PureWhite,
                ),
                cursorBrush = SolidColor(TrenCheckColors.PureWhite),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun FlatStationSheetRow(
    station: StationEntity,
    isSelected: Boolean,
    showLineTag: Boolean,
    onClick: () -> Unit,
    showLinePill: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .background(if (isSelected) TrenCheckColors.SelectedCardSurface else TrenCheckColors.CardSurface)
            .tactileClickable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrainLineIcon(
            lineCode = station.lineCode,
            size = 28.dp,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = station.name,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = when {
                station.transferNote != null -> "↔ ${station.transferNote}"
                station.segmentNote != null -> station.segmentNote
                else -> null
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (showLinePill) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = station.lineCode,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
                )
            }
        }

        if (isSelected) {
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = TrenCheckColors.PureWhite,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Strict single-line Origin station picker sheet ("Select [Line] Origin") with zero cross-line tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginLineStationPickerSheet(
    lineCode: String,
    stations: List<StationEntity>,
    selectedStationId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(stations, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) {
            stations
        } else {
            stations.filter { station ->
                station.name.lowercase(Locale.ROOT).contains(query) ||
                    station.code.lowercase(Locale.ROOT).contains(query) ||
                    (station.segmentNote?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                    (station.transferNote?.lowercase(Locale.ROOT)?.contains(query) == true)
            }
        }
    }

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
                .fillMaxHeight(0.84f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Select $lineCode Origin",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TrenCheckColors.SecondaryText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search $lineCode station or code",
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                itemsIndexed(filtered, key = { _, s -> s.id }) { index, station ->
                    FlatStationSheetRow(
                        station = station,
                        isSelected = station.id == selectedStationId,
                        showLineTag = false,
                        onClick = {
                            onSelectStation(station)
                            onDismiss()
                        },
                    )
                    if (index < filtered.lastIndex) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = TrenCheckColors.SubtleDivider,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Smart Destination picker sheet:
 * - Pre-selects [activeLineCode] so same-line stations appear immediately at the top.
 * - Includes compact 2-pill toggle: [activeLineCode] | All Lines.
 * - Typing any search query automatically searches across all 51 stations, surfacing
 *   cross-line matches with clear monochrome line pills (LRT-1, LRT-2, MRT-3).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationStationPickerSheet(
    activeLineCode: String,
    allStations: List<StationEntity>,
    selectedStationId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAllLines by remember(activeLineCode) { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val trimmedQuery = searchQuery.trim()
    val isCrossLineView = showAllLines || trimmedQuery.isNotEmpty()

    val filtered = remember(allStations, activeLineCode, showAllLines, trimmedQuery) {
        val query = trimmedQuery.lowercase(Locale.ROOT)
        val candidates = if (query.isNotEmpty()) {
            // Search across all 51 stations automatically, placing active-line matches first
            allStations
                .filter { station ->
                    station.name.lowercase(Locale.ROOT).contains(query) ||
                        station.code.lowercase(Locale.ROOT).contains(query) ||
                        station.lineCode.lowercase(Locale.ROOT).contains(query) ||
                        (station.segmentNote?.lowercase(Locale.ROOT)?.contains(query) == true) ||
                        (station.transferNote?.lowercase(Locale.ROOT)?.contains(query) == true)
                }
                .sortedWith(
                    compareBy<StationEntity> { it.lineCode != activeLineCode }
                        .thenBy { it.lineCode }
                        .thenBy { it.sequence },
                )
        } else if (showAllLines) {
            allStations.sortedWith(
                compareBy<StationEntity> { it.lineCode != activeLineCode }
                    .thenBy { it.lineCode }
                    .thenBy { it.sequence },
            )
        } else {
            allStations
                .filter { it.lineCode == activeLineCode }
                .sortedBy { it.sequence }
        }
        candidates
    }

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
                .fillMaxHeight(0.84f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Select Destination",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TrenCheckColors.SecondaryText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search any station or code",
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compact 2-pill filter bar: [Active Line] | All Lines
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MonochromeChip(
                        label = activeLineCode,
                        selected = !showAllLines && trimmedQuery.isEmpty(),
                        onClick = {
                            showAllLines = false
                            searchQuery = ""
                        },
                        leadingIcon = {
                            TrainLineIcon(lineCode = activeLineCode, size = 20.dp)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    MonochromeChip(
                        label = "All Lines",
                        selected = showAllLines || trimmedQuery.isNotEmpty(),
                        onClick = { showAllLines = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No matching station found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    itemsIndexed(filtered, key = { _, s -> s.id }) { index, station ->
                        FlatStationSheetRow(
                            station = station,
                            isSelected = station.id == selectedStationId,
                            showLineTag = false,
                            showLinePill = isCrossLineView,
                            onClick = {
                                onSelectStation(station)
                                onDismiss()
                            },
                        )
                        if (index < filtered.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = TrenCheckColors.SubtleDivider,
                            )
                        }
                    }
                }
            }
        }
    }
}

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
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f),
        ) {
            // Header + search + line chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TrenCheckColors.SecondaryText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search station or code",
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LINE_FILTERS.forEach { lineCode ->
                        MonochromeChip(
                            label = lineCode ?: "ALL",
                            selected = selectedLine == lineCode,
                            onClick = { selectedLine = lineCode },
                            leadingIcon = lineCode?.let { code ->
                                { TrainLineIcon(lineCode = code, size = 20.dp) }
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                itemsIndexed(filtered, key = { _, s -> s.id }) { index, station ->
                    FlatStationSheetRow(
                        station = station,
                        isSelected = station.id == selectedStationId,
                        showLineTag = true,
                        onClick = {
                            onSelectStation(station)
                            onDismiss()
                        },
                    )
                    if (index < filtered.lastIndex) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = TrenCheckColors.SubtleDivider,
                        )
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
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Sync / Reload Balance",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    Text(
                        text = "${card.label} · Current: ${card.formattedBalance()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = TrenCheckColors.SecondaryText,
                        modifier = Modifier.size(20.dp),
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
                    focusedContainerColor = TrenCheckColors.PureBlack,
                    unfocusedContainerColor = TrenCheckColors.PureBlack,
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
