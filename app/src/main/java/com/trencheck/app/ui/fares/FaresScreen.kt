package com.trencheck.app.ui.fares

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.CompactSheetSearchBar
import com.trencheck.app.ui.components.FlatStationSheetRow
import com.trencheck.app.ui.components.MonochromeChip
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.QuestrialFontFamily
import com.trencheck.app.ui.theme.TrenCheckColors
import java.util.Locale

private val RAIL_LINES = listOf(
    "LRT-1" to 25,
    "LRT-2" to 13,
    "MRT-3" to 13,
)

@Composable
fun FaresScreen(
    viewModel: FaresViewModel,
    onViewStationGate: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showOriginPickerSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Header + List/Map View Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Fares & Line Map",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = "Offline station fare table",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ViewModePill(
                    label = "List",
                    selected = uiState.viewMode == FaresViewMode.LIST,
                    onClick = { viewModel.onSelectViewMode(FaresViewMode.LIST) },
                )
                ViewModePill(
                    label = "Map",
                    selected = uiState.viewMode == FaresViewMode.MAP,
                    onClick = { viewModel.onSelectViewMode(FaresViewMode.MAP) },
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Line Tabs: LRT-1 (25), LRT-2 (13), MRT-3 (13)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RAIL_LINES.forEach { (lineCode, count) ->
                MonochromeChip(
                    label = "$lineCode ($count)",
                    selected = uiState.selectedLineCode == lineCode,
                    onClick = { viewModel.onSelectLine(lineCode) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Bar: 1-tap Tappable CommuterType Switcher + Stored Value | Single Journey Toggle (48.dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.PureWhite, CircleShape)
                    .clickable(onClick = viewModel::onToggleCommuterType)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (uiState.commuterType) {
                        CommuterType.REGULAR -> "REGULAR ⇄"
                        CommuterType.DISCOUNTED -> "50% DISC ⇄"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TicketFilterCell(
                    label = "Stored Value",
                    selected = uiState.ticketMode == TicketMode.BEEP_CARD,
                    onClick = { viewModel.onSelectTicketMode(TicketMode.BEEP_CARD) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                TicketFilterCell(
                    label = "Single Journey",
                    selected = uiState.ticketMode == TicketMode.SJT,
                    onClick = { viewModel.onSelectTicketMode(TicketMode.SJT) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Full-Width Origin Station Dropdown Card (52.dp height)
        OriginSelectorDropdown(
            origin = uiState.originStation,
            onClick = { showOriginPickerSheet = true },
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Tapped Station Preview Card (shows both Stored Value & SJT fares + Set Origin + Exit Gate)
        val preview = uiState.previewRow
        val origin = uiState.originStation
        if (preview != null && origin != null) {
            StationFarePreviewCard(
                origin = origin,
                row = preview,
                commuterType = uiState.commuterType,
                onSetAsOrigin = { viewModel.onSelectOriginStation(preview.destination.id) },
                onViewExitGate = { onViewStationGate(preview.destination.name) },
                onDismiss = viewModel::onDismissPreview,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        when (uiState.viewMode) {
            FaresViewMode.LIST -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    itemsIndexed(
                        items = uiState.fareRows,
                        key = { _, row -> row.destination.id },
                    ) { _, row ->
                        val isOrigin = row.destination.id == uiState.originStationId
                        FareMatrixRowItem(
                            row = row,
                            isOrigin = isOrigin,
                            isPreviewed = row.destination.id == uiState.previewStationId,
                            onClick = { viewModel.onTapStationRow(row.destination.id) },
                        )
                    }
                }
            }

            FaresViewMode.MAP -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    itemsIndexed(
                        items = uiState.fareRows,
                        key = { _, row -> "map_${row.destination.id}" },
                    ) { index, row ->
                        if (row.destination.id == "LRT1-RED") {
                            CaviteExtensionDivider()
                        }
                        SchematicMapStationNode(
                            row = row,
                            isFirst = index == 0,
                            isLast = index == uiState.fareRows.lastIndex,
                            isOrigin = row.destination.id == uiState.originStationId,
                            isPreviewed = row.destination.id == uiState.previewStationId,
                            isHome = row.destination.id == uiState.homeStationId,
                            onClick = { viewModel.onTapStationRow(row.destination.id) },
                        )
                    }
                }
            }
        }
    }

    if (showOriginPickerSheet) {
        LineOriginPickerSheet(
            lineCode = uiState.selectedLineCode,
            stations = uiState.lineStations,
            selectedOriginId = uiState.originStationId,
            onSelectStation = { station ->
                viewModel.onSelectOriginStation(station.id)
                showOriginPickerSheet = false
            },
            onDismiss = { showOriginPickerSheet = false },
        )
    }
}

@Composable
private fun OriginSelectorDropdown(
    origin: StationEntity?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ORIGIN",
                style = MaterialTheme.typography.labelSmall,
                color = TrenCheckColors.SecondaryText,
            )
            Text(
                text = if (origin != null) "${origin.code} · ${origin.name}" else "Select origin station",
                fontFamily = QuestrialFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Change ▾",
            style = MaterialTheme.typography.labelLarge,
            color = TrenCheckColors.PureWhite,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LineOriginPickerSheet(
    lineCode: String,
    stations: List<StationEntity>,
    selectedOriginId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(stations, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            stations
        } else {
            stations.filter { station ->
                station.name.lowercase(Locale.ROOT).contains(q) ||
                    station.code.lowercase(Locale.ROOT).contains(q) ||
                    (station.segmentNote?.lowercase(Locale.ROOT)?.contains(q) == true) ||
                    (station.transferNote?.lowercase(Locale.ROOT)?.contains(q) == true)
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
                .fillMaxHeight(0.78f),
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
                        fontFamily = QuestrialFontFamily,
                        fontWeight = FontWeight.Normal,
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
                    placeholder = "Search station name or code...",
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
                        isSelected = station.id == selectedOriginId,
                        showLineTag = false,
                        onClick = { onSelectStation(station) },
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

@Composable
private fun ViewModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .fillMaxHeight()
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        )
    }
}

@Composable
private fun TicketFilterCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
            maxLines = 1,
        )
    }
}

@Composable
private fun TransferHubPill(
    transferTarget: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(TrenCheckColors.PureBlack)
            .border(1.dp, TrenCheckColors.HairlineBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = "↔ $transferTarget",
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
            maxLines = 1,
        )
    }
}

@Composable
private fun FareMatrixRowItem(
    row: StationFareRow,
    isOrigin: Boolean,
    isPreviewed: Boolean,
    onClick: () -> Unit,
) {
    val isHighlighted = isOrigin || isPreviewed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(
                width = if (isOrigin) 1.5.dp else 1.dp,
                color = if (isHighlighted) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                shape = TrenCheckCardShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = row.destination.code,
            style = MaterialTheme.typography.titleMedium,
            color = TrenCheckColors.PureWhite,
            modifier = Modifier.width(46.dp),
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.destination.name,
                fontFamily = QuestrialFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                color = TrenCheckColors.PureWhite,
            )
            val subtitle = buildList {
                if (!isOrigin) {
                    add("${row.stopCount} ${if (row.stopCount == 1) "stop" else "stops"}")
                }
                row.destination.segmentNote?.let { add(it) }
            }.joinToString(" · ")
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
            if (row.destination.transferNote != null) {
                Spacer(modifier = Modifier.height(4.dp))
                TransferHubPill(transferTarget = row.destination.transferNote)
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        if (isOrigin) {
            MonochromeTag(text = "ORIGIN", inverted = true)
        } else {
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(row.fareCentavos),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TrenCheckColors.PureWhite,
            )
        }
    }
}

@Composable
private fun StationFarePreviewCard(
    origin: StationEntity,
    row: StationFareRow,
    commuterType: CommuterType,
    onSetAsOrigin: () -> Unit,
    onViewExitGate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val rateTag = when (commuterType) {
        CommuterType.REGULAR -> "REGULAR"
        CommuterType.DISCOUNTED -> "50% DISC"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.5.dp, TrenCheckColors.PureWhite, TrenCheckCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${origin.code} → ${row.destination.code} · ${row.stopCount} ${if (row.stopCount == 1) "STOP" else "STOPS"} · $rateTag",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = "${origin.name} to ${row.destination.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close preview",
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "STORED VALUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = BeepCardEntity.formatPesoFromCentavos(row.storedValueFareCentavos),
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "SINGLE JOURNEY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = BeepCardEntity.formatPesoFromCentavos(row.sjtFareCentavos),
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.PureWhite)
                    .clickable(onClick = onSetAsOrigin)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Set ${row.destination.code} as Origin",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrenCheckColors.PureBlack,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(TrenCheckButtonShape)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .clickable(onClick = onViewExitGate)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Exit Gate →",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CaviteExtensionDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = TrenCheckColors.HairlineBorder,
        )
        Text(
            text = "CAVITE EXTENSION PHASE 1",
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = TrenCheckColors.HairlineBorder,
        )
    }
}

@Composable
private fun SchematicMapStationNode(
    row: StationFareRow,
    isFirst: Boolean,
    isLast: Boolean,
    isOrigin: Boolean,
    isPreviewed: Boolean,
    isHome: Boolean,
    onClick: () -> Unit,
) {
    val isTransfer = row.destination.transferStationId != null
    val isHighlighted = isOrigin || isPreviewed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Vertical monochrome transit spine & node
        Canvas(
            modifier = Modifier
                .width(34.dp)
                .height(if (isTransfer) 76.dp else 64.dp),
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val lineStroke = 3.dp.toPx()

            if (!isFirst) {
                drawLine(
                    color = TrenCheckColors.PureWhite,
                    start = Offset(cx, 0f),
                    end = Offset(cx, cy),
                    strokeWidth = lineStroke,
                )
            }
            if (!isLast) {
                drawLine(
                    color = TrenCheckColors.PureWhite,
                    start = Offset(cx, cy),
                    end = Offset(cx, size.height),
                    strokeWidth = lineStroke,
                )
            }

            val outerRadius = when {
                isTransfer -> 9.dp.toPx()
                isOrigin || isPreviewed -> 8.dp.toPx()
                else -> 6.dp.toPx()
            }

            drawCircle(
                color = if (isOrigin || isPreviewed) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
                radius = outerRadius,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = TrenCheckColors.PureWhite,
                radius = outerRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx()),
            )
            if (isTransfer) {
                drawCircle(
                    color = if (isOrigin || isPreviewed) TrenCheckColors.PureBlack else TrenCheckColors.PureWhite,
                    radius = 3.5.dp.toPx(),
                    center = Offset(cx, cy),
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(TrenCheckCardShape)
                .background(if (isHighlighted) TrenCheckColors.CardSurface else TrenCheckColors.PureBlack)
                .border(
                    width = if (isOrigin) 1.5.dp else if (isPreviewed) 1.dp else 0.dp,
                    color = if (isHighlighted) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
                    shape = TrenCheckCardShape,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = row.destination.code,
                        fontFamily = QuestrialFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        letterSpacing = 0.4.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    Text(
                        text = row.destination.name,
                        fontFamily = QuestrialFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isHome) {
                        MonochromeTag(text = "HOME")
                    }
                }
                val subtitle = buildList {
                    if (!isOrigin) {
                        add("${row.stopCount} ${if (row.stopCount == 1) "stop" else "stops"}")
                    }
                    row.destination.segmentNote?.let { add(it) }
                }.joinToString(" · ")
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                if (row.destination.transferNote != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TransferHubPill(transferTarget = row.destination.transferNote)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isOrigin) {
                MonochromeTag(text = "ORIGIN", inverted = true)
            } else {
                Text(
                    text = BeepCardEntity.formatPesoFromCentavos(row.fareCentavos),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TrenCheckColors.PureWhite,
                )
            }
        }
    }
}
