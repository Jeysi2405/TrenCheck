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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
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

        // Header + Pill-Rounded List/Map View Mode Toggle (48.dp height, CircleShape)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fares & Line Map",
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = "Tap any station to set origin",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrenCheckColors.SecondaryText,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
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

        Spacer(modifier = Modifier.height(12.dp))

        // Line Selector Pills with official mini emblems (CircleShape, 48.dp min height, 8.dp spacing)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RAIL_LINES.forEach { (lineCode, _) ->
                MonochromeChip(
                    label = lineCode,
                    selected = uiState.selectedLineCode == lineCode,
                    onClick = { viewModel.onSelectLine(lineCode) },
                    leadingIcon = {
                        TrainLineIcon(lineCode = lineCode, size = 20.dp)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Bar: 1-tap CommuterType Pill + Stored Value | Single Journey Pill Toggle (48.dp, CircleShape)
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
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (uiState.commuterType) {
                        CommuterType.REGULAR -> "REGULAR ⇄"
                        CommuterType.DISCOUNTED -> "50% DISC ⇄"
                    },
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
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

        Spacer(modifier = Modifier.height(10.dp))

        // Full-Width Pill-Rounded Origin Station Selector Button (CircleShape, 52.dp height)
        OriginSelectorDropdown(
            origin = uiState.originStation,
            onClick = { showOriginPickerSheet = true },
        )

        Spacer(modifier = Modifier.height(10.dp))

        when (uiState.viewMode) {
            FaresViewMode.LIST -> {
                // Miller's Law: clean flat rows separated by 1.dp #1F1F1F dividers;
                // rounded 1.5.dp #FFFFFF outline ONLY on the active ORIGIN row.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    itemsIndexed(
                        items = uiState.fareRows,
                        key = { _, row -> row.destination.id },
                    ) { index, row ->
                        val isOrigin = row.destination.id == uiState.originStationId
                        val nextIsOrigin = uiState.fareRows.getOrNull(index + 1)?.destination?.id == uiState.originStationId

                        FareMatrixRowItem(
                            row = row,
                            isOrigin = isOrigin,
                            onClick = { viewModel.onSelectOriginStation(row.destination.id) },
                        )

                        if (index < uiState.fareRows.lastIndex && !isOrigin && !nextIsOrigin) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = TrenCheckColors.SubtleDivider,
                            )
                        }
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
                            isHome = row.destination.id == uiState.homeStationId,
                            onClick = { viewModel.onSelectOriginStation(row.destination.id) },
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
            .clip(CircleShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (origin != null) {
                TrainLineIcon(lineCode = origin.lineCode, size = 26.dp)
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ORIGIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = origin?.name ?: "Select origin station",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Change",
                style = MaterialTheme.typography.labelLarge,
                color = TrenCheckColors.PureWhite,
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TrenCheckColors.SecondaryText,
                modifier = Modifier.size(18.dp),
            )
        }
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
            .clip(CircleShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 12.sp,
            letterSpacing = 0.4.sp,
            color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
            maxLines = 1,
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
            .clip(CircleShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.3.sp,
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
            .clip(CircleShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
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
    onClick: () -> Unit,
) {
    val rowModifier = if (isOrigin) {
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .defaultMinSize(minHeight = 56.dp)
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(
                width = 1.5.dp,
                color = TrenCheckColors.PureWhite,
                shape = TrenCheckCardShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrainLineIcon(
            lineCode = row.destination.lineCode,
            size = 26.dp,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.destination.name,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TrenCheckColors.PureWhite,
            )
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
    isHome: Boolean,
    onClick: () -> Unit,
) {
    val isTransfer = row.destination.transferStationId != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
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
                isOrigin -> 8.dp.toPx()
                else -> 6.dp.toPx()
            }

            drawCircle(
                color = if (isOrigin) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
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
                    color = if (isOrigin) TrenCheckColors.PureBlack else TrenCheckColors.PureWhite,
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
                .background(if (isOrigin) TrenCheckColors.CardSurface else TrenCheckColors.PureBlack)
                .then(
                    if (isOrigin) {
                        Modifier.border(
                            width = 1.5.dp,
                            color = TrenCheckColors.PureWhite,
                            shape = TrenCheckCardShape,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TrainLineIcon(
                        lineCode = row.destination.lineCode,
                        size = 26.dp,
                    )
                    Text(
                        text = row.destination.name,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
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
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TrenCheckColors.PureWhite,
                )
            }
        }
    }
}
