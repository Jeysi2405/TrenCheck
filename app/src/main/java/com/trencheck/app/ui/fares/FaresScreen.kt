package com.trencheck.app.ui.fares

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.MonochromeChip
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors

private val RAIL_LINES = listOf(
    "LRT-1" to 25,
    "LRT-2" to 13,
    "MRT-3" to 13,
)

@Composable
fun FaresScreen(
    viewModel: FaresViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Header + View Mode switch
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
                    text = "Offline station matrix",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }

            Row(
                modifier = Modifier
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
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

        // Segmented Line Tabs: LRT-1 (25), LRT-2 (13), MRT-3 (13)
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

        // Filter Bar: CommuterType badge + Stored Value / SJT toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.PureWhite, CircleShape)
                    .clickable(onClick = viewModel::onToggleCommuterType)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(
                    text = when (uiState.commuterType) {
                        CommuterType.REGULAR -> "REGULAR"
                        CommuterType.DISCOUNTED -> "50% OFF"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(TrenCheckButtonShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckButtonShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TicketFilterCell(
                    label = "Stored Value (Beep)",
                    selected = uiState.ticketMode == TicketMode.BEEP_CARD,
                    onClick = { viewModel.onSelectTicketMode(TicketMode.BEEP_CARD) },
                    modifier = Modifier.weight(1f),
                )
                TicketFilterCell(
                    label = "Single Journey (SJT)",
                    selected = uiState.ticketMode == TicketMode.SJT,
                    onClick = { viewModel.onSelectTicketMode(TicketMode.SJT) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Origin selector strip
        Text(
            text = "ORIGIN STATION (${uiState.originStation?.name ?: "-"})",
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            uiState.lineStations.forEach { station ->
                val isOrigin = station.id == uiState.originStationId
                MonochromeChip(
                    label = "${station.code} · ${station.name}",
                    selected = isOrigin,
                    onClick = { viewModel.onSelectOriginStation(station.id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Map Selection Preview Banner (when in MAP view and a node was tapped)
        val inspected = uiState.inspectedMapRow
        if (uiState.viewMode == FaresViewMode.MAP && inspected != null && uiState.originStation != null) {
            MapFarePreviewBanner(
                origin = uiState.originStation!!,
                row = inspected,
                ticketMode = uiState.ticketMode,
                onMakeOrigin = { viewModel.onSelectOriginStation(inspected.destination.id) },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        when (uiState.viewMode) {
            FaresViewMode.LIST -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 96.dp),
                ) {
                    itemsIndexed(
                        items = uiState.fareRows,
                        key = { _, row -> row.destination.id },
                    ) { _, row ->
                        FareMatrixRowItem(
                            row = row,
                            isOrigin = row.destination.id == uiState.originStationId,
                            onClick = { viewModel.onSelectOriginStation(row.destination.id) },
                        )
                    }
                }
            }

            FaresViewMode.MAP -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 96.dp),
                ) {
                    itemsIndexed(
                        items = uiState.fareRows,
                        key = { _, row -> "map_${row.destination.id}" },
                    ) { index, row ->
                        val isCaviteStart = row.destination.id == "LRT1-RED"
                        if (isCaviteStart) {
                            CaviteExtensionDivider()
                        }
                        SchematicMapStationNode(
                            row = row,
                            isFirst = index == 0,
                            isLast = index == uiState.fareRows.lastIndex,
                            isOrigin = row.destination.id == uiState.originStationId,
                            isInspected = row.destination.id == uiState.inspectedMapStationId,
                            isHome = row.destination.id == uiState.homeStationId,
                            onClick = { viewModel.onTapMapStation(row.destination.id) },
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
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
            .clip(TrenCheckButtonShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 6.dp),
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
private fun FareMatrixRowItem(
    row: StationFareRow,
    isOrigin: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(
                width = if (isOrigin) 1.5.dp else 1.dp,
                color = if (isOrigin) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = row.destination.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
                if (isOrigin) {
                    MonochromeTag(text = "ORIGIN", inverted = true)
                }
            }
            val meta = buildList {
                if (!isOrigin) {
                    add("${row.stopCount} ${if (row.stopCount == 1) "stop" else "stops"}")
                }
                row.destination.transferNote?.let { add(it) }
                row.destination.segmentNote?.let { add(it) }
            }.joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = if (isOrigin) "—" else BeepCardEntity.formatPesoFromCentavos(row.fareCentavos),
            style = MaterialTheme.typography.titleMedium,
            color = TrenCheckColors.PureWhite,
        )
    }
}

@Composable
private fun MapFarePreviewBanner(
    origin: StationEntity,
    row: StationFareRow,
    ticketMode: TicketMode,
    onMakeOrigin: () -> Unit,
) {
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
                    text = "${origin.code} → ${row.destination.code} · ${row.stopCount} ${if (row.stopCount == 1) "STOP" else "STOPS"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = "${origin.name} to ${row.destination.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(row.fareCentavos),
                style = MaterialTheme.typography.headlineSmall,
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
                text = if (ticketMode == TicketMode.BEEP_CARD) "Stored Value (Beep)" else "Single Journey (SJT)",
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
            if (row.destination.id != origin.id) {
                Text(
                    text = "Set as Origin",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.clickable(onClick = onMakeOrigin),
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
    isInspected: Boolean,
    isHome: Boolean,
    onClick: () -> Unit,
) {
    val isTransfer = row.destination.transferStationId != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Vertical monochrome transit spine & node
        Canvas(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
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
                isOrigin || isInspected -> 8.dp.toPx()
                else -> 6.dp.toPx()
            }

            // Station node circle
            drawCircle(
                color = if (isOrigin || isInspected) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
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
                    color = if (isOrigin || isInspected) TrenCheckColors.PureBlack else TrenCheckColors.PureWhite,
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
                .background(if (isInspected || isOrigin) TrenCheckColors.CardSurface else TrenCheckColors.PureBlack)
                .border(
                    width = if (isInspected || isOrigin) 1.dp else 0.dp,
                    color = if (isInspected || isOrigin) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
                    shape = TrenCheckCardShape,
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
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
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Text(
                        text = row.destination.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                    )
                    if (isHome) {
                        MonochromeTag(text = "HOME")
                    }
                }
                if (row.destination.transferNote != null) {
                    Text(
                        text = row.destination.transferNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }

            Text(
                text = if (isOrigin) "ORIGIN" else BeepCardEntity.formatPesoFromCentavos(row.fareCentavos),
                style = MaterialTheme.typography.labelLarge,
                color = if (isOrigin) TrenCheckColors.SecondaryText else TrenCheckColors.PureWhite,
            )
        }
    }
}
