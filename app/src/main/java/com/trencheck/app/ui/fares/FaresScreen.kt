package com.trencheck.app.ui.fares

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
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
import com.trencheck.app.ui.components.SlidingPillSegmentedControl
import com.trencheck.app.ui.components.SlidingSegmentOption
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable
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

            val viewModeOptions = remember {
                listOf(
                    SlidingSegmentOption(label = "List"),
                    SlidingSegmentOption(label = "Map"),
                )
            }
            SlidingPillSegmentedControl(
                options = viewModeOptions,
                selectedIndex = if (uiState.viewMode == FaresViewMode.LIST) 0 else 1,
                onSelect = { idx ->
                    viewModel.onSelectViewMode(if (idx == 0) FaresViewMode.LIST else FaresViewMode.MAP)
                },
                modifier = Modifier.width(136.dp),
                height = 48.dp,
                trackColor = TrenCheckColors.CardSurface,
                cellSpacing = 4.dp,
            )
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

        // Filter Bar: 1-tap CommuterType Pill + Sliding Stored Value | Single Journey Pill Toggle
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
                    .tactileClickable(role = Role.Button, onClick = viewModel::onToggleCommuterType)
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

            val ticketOptions = remember {
                listOf(
                    SlidingSegmentOption(label = "Stored Value"),
                    SlidingSegmentOption(label = "Single Journey"),
                )
            }
            SlidingPillSegmentedControl(
                options = ticketOptions,
                selectedIndex = if (uiState.ticketMode == TicketMode.BEEP_CARD) 0 else 1,
                onSelect = { idx ->
                    viewModel.onSelectTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
                },
                modifier = Modifier.weight(1f),
                height = 48.dp,
                trackColor = TrenCheckColors.CardSurface,
                cellSpacing = 4.dp,
                fontSizeSp = 11,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Full-Width Pill-Rounded Origin Station Selector Button (CircleShape, 52.dp height)
        OriginSelectorDropdown(
            origin = uiState.originStation,
            onClick = { showOriginPickerSheet = true },
        )

        Spacer(modifier = Modifier.height(10.dp))

        Crossfade(
            targetState = uiState.viewMode,
            animationSpec = tween(200),
            modifier = Modifier.weight(1f),
            label = "fares_list_map_crossfade",
        ) { mode ->
            when (mode) {
                FaresViewMode.LIST -> {
                    // Miller's Law: clean flat rows separated by 1.dp #1F1F1F dividers;
                    // animated 1.5.dp #FFFFFF outline ONLY on the active ORIGIN row.
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 104.dp),
                    ) {
                        itemsIndexed(
                            items = uiState.fareRows,
                            key = { _, row -> row.destination.id },
                        ) { index, row ->
                            val isOrigin = row.destination.id == uiState.originStationId
                            val nextIsOrigin = uiState.fareRows.getOrNull(index + 1)?.destination?.id == uiState.originStationId

                            Column(modifier = Modifier.animateItem()) {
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
                }

                FaresViewMode.MAP -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 104.dp),
                    ) {
                        itemsIndexed(
                            items = uiState.fareRows,
                            key = { _, row -> "map_${row.destination.id}" },
                        ) { index, row ->
                            Column(modifier = Modifier.animateItem()) {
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
            .tactileClickable(role = Role.Button, onClick = onClick)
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
    val bgColor by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.CardSurface else Color.Transparent,
        animationSpec = tween(200),
        label = "fare_row_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.PureWhite else Color.Transparent,
        animationSpec = tween(200),
        label = "fare_row_border",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isOrigin) 4.dp else 0.dp)
            .defaultMinSize(minHeight = 56.dp)
            .clip(TrenCheckCardShape)
            .background(bgColor)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = TrenCheckCardShape,
            )
            .tactileClickable(role = Role.Button, pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = if (isOrigin) 14.dp else 6.dp, vertical = 12.dp),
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
    val nodeRadiusDp by animateFloatAsState(
        targetValue = when {
            isTransfer -> 9f
            isOrigin -> 8f
            else -> 6f
        },
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "map_node_radius",
    )
    val nodeFillColor by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
        animationSpec = tween(200),
        label = "map_node_fill",
    )
    val transferDotColor by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.PureBlack else TrenCheckColors.PureWhite,
        animationSpec = tween(200),
        label = "map_transfer_dot",
    )
    val cardBg by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.CardSurface else TrenCheckColors.PureBlack,
        animationSpec = tween(200),
        label = "map_card_bg",
    )
    val cardBorder by animateColorAsState(
        targetValue = if (isOrigin) TrenCheckColors.PureWhite else Color.Transparent,
        animationSpec = tween(200),
        label = "map_card_border",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .tactileClickable(role = Role.Button, pressedScale = 0.98f, onClick = onClick)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Vertical monochrome transit spine & animated origin node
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

            val outerRadius = nodeRadiusDp.dp.toPx()

            drawCircle(
                color = nodeFillColor,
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
                    color = transferDotColor,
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
                .background(cardBg)
                .border(
                    width = 1.5.dp,
                    color = cardBorder,
                    shape = TrenCheckCardShape,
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
