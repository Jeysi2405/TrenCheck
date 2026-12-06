package com.trencheck.app.ui.fares

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.trencheck.app.ui.components.OriginLineStationPickerSheet
import com.trencheck.app.ui.components.SlidingPillSegmentedControl
import com.trencheck.app.ui.components.SlidingSegmentOption
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable

private val FARES_RAIL_LINES = listOf("LRT-1", "LRT-2", "MRT-3")
private val ActiveOriginCardSurface = Color(0xFF141414)
private val ActiveOriginCardShape = RoundedCornerShape(16.dp)
private val FilterPillSurface = Color(0xFF1A1A1A)
private val FilterPillBorder = Color(0xFF383838)

@Composable
fun FaresScreen(
    viewModel: FaresViewModel,
    onViewStationGate: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showOriginPickerSheet by remember { mutableStateOf(false) }

    var discountFlipTarget by remember { mutableFloatStateOf(0f) }
    val discountFlip by animateFloatAsState(
        targetValue = discountFlipTarget,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "fares_discount_arrow_flip",
    )

    val viewModeOptions = remember {
        listOf(
            SlidingSegmentOption(label = "List"),
            SlidingSegmentOption(label = "Map"),
        )
    }
    val lineOptions = remember {
        FARES_RAIL_LINES.map { code ->
            SlidingSegmentOption(
                label = code,
                leadingIcon = { TrainLineIcon(lineCode = code, size = 18.dp) },
            )
        }
    }
    val ticketOptions = remember {
        listOf(
            SlidingSegmentOption(label = "Stored Value"),
            SlidingSegmentOption(label = "Single Journey"),
        )
    }
    val selectedLineIndex = FARES_RAIL_LINES.indexOf(uiState.selectedLineCode).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Compact Header Row (48.dp height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fares & Line Map",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Tap any station to set origin",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            SlidingPillSegmentedControl(
                options = viewModeOptions,
                selectedIndex = if (uiState.viewMode == FaresViewMode.LIST) 0 else 1,
                onSelect = { idx ->
                    viewModel.onSelectViewMode(if (idx == 0) FaresViewMode.LIST else FaresViewMode.MAP)
                },
                modifier = Modifier.width(124.dp),
                height = 38.dp,
                trackColor = TrenCheckColors.CardSurface,
                cellSpacing = 4.dp,
                fontSizeSp = 12,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Unified 3-Segment Train Line Pill (42.dp height)
        SlidingPillSegmentedControl(
            options = lineOptions,
            selectedIndex = selectedLineIndex,
            onSelect = { idx -> viewModel.onSelectLine(FARES_RAIL_LINES[idx]) },
            modifier = Modifier.fillMaxWidth(),
            height = 42.dp,
            trackColor = TrenCheckColors.CardSurface,
            cellSpacing = 6.dp,
            fontSizeSp = 12,
        )

        // 3.dp + 5.dp transparent vertical touch margin on the 48.dp-tall pill = 8.dp visual top gap
        Spacer(modifier = Modifier.height(3.dp))

        // 3. Fare Type & Ticket Mode Filter Row (38.dp visual height, 8.dp horizontal gap)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left Pill (REGULAR ⇄ / 50% DISC ⇄): 38.dp height inside 48.dp min touch target
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .tactileClickable(role = Role.Button) {
                        discountFlipTarget += 180f
                        viewModel.onToggleCommuterType()
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Surface(
                    modifier = Modifier
                        .height(38.dp)
                        .animateContentSize(
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
                        ),
                    shape = CircleShape,
                    color = FilterPillSurface,
                    border = BorderStroke(1.dp, FilterPillBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = when (uiState.commuterType) {
                                CommuterType.REGULAR -> "REGULAR"
                                CommuterType.DISCOUNTED -> "50% DISC"
                            },
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 0.3.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = "⇄",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureWhite,
                            modifier = Modifier.graphicsLayer {
                                rotationY = discountFlip
                            },
                        )
                    }
                }
            }

            // Right Toggle (Stored Value | Single Journey): 38.dp height, CircleShape
            SlidingPillSegmentedControl(
                options = ticketOptions,
                selectedIndex = if (uiState.ticketMode == TicketMode.BEEP_CARD) 0 else 1,
                onSelect = { idx ->
                    viewModel.onSelectTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
                },
                modifier = Modifier.weight(1f),
                height = 38.dp,
                trackColor = TrenCheckColors.CardSurface,
                cellSpacing = 4.dp,
                fontSizeSp = 12,
            )
        }

        // 5.dp bottom touch margin + 3.dp spacer = 8.dp visual top gap above ORIGIN selector pill
        Spacer(modifier = Modifier.height(3.dp))

        // 4. Compact ORIGIN Selector Pill (46.dp height)
        CompactOriginSelectorPill(
            selectedLineCode = uiState.selectedLineCode,
            origin = uiState.originStation,
            onClick = { showOriginPickerSheet = true },
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 5. Crossfade between List and Continuous Schematic Map Views
        Crossfade(
            targetState = uiState.viewMode,
            animationSpec = tween(200),
            modifier = Modifier.weight(1f),
            label = "fares_list_map_crossfade",
        ) { mode ->
            when (mode) {
                FaresViewMode.LIST -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 108.dp),
                    ) {
                        itemsIndexed(
                            items = uiState.fareRows,
                            key = { _, row -> row.destination.id },
                        ) { index, row ->
                            val isOrigin = row.destination.id == uiState.originStationId
                            val nextIsOrigin =
                                uiState.fareRows.getOrNull(index + 1)?.destination?.id == uiState.originStationId

                            Column(modifier = Modifier.animateItem()) {
                                if (isOrigin) {
                                    Box(modifier = Modifier.padding(vertical = 4.dp)) {
                                        ActiveOriginStationCard(
                                            station = row.destination,
                                            onClick = { viewModel.onTapStationRow(row.destination.id) },
                                        )
                                    }
                                } else {
                                    DestinationFareRow(
                                        row = row,
                                        onClick = { viewModel.onTapStationRow(row.destination.id) },
                                    )
                                    if (index < uiState.fareRows.lastIndex && !nextIsOrigin) {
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

                FaresViewMode.MAP -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 108.dp),
                    ) {
                        itemsIndexed(
                            items = uiState.fareRows,
                            key = { _, row -> "map_${row.destination.id}" },
                        ) { index, row ->
                            val isOrigin = row.destination.id == uiState.originStationId
                            val nextIsOrigin =
                                uiState.fareRows.getOrNull(index + 1)?.destination?.id == uiState.originStationId

                            ContinuousSchematicMapRow(
                                row = row,
                                isFirst = index == 0,
                                isLast = index == uiState.fareRows.lastIndex,
                                isOrigin = isOrigin,
                                showBottomDivider = !isOrigin && index < uiState.fareRows.lastIndex && !nextIsOrigin,
                                onClick = { viewModel.onTapStationRow(row.destination.id) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showOriginPickerSheet) {
        OriginLineStationPickerSheet(
            lineCode = uiState.selectedLineCode,
            stations = uiState.lineStations,
            selectedStationId = uiState.originStationId,
            onSelectStation = { station ->
                viewModel.onSelectOriginStation(station.id)
                showOriginPickerSheet = false
            },
            onDismiss = { showOriginPickerSheet = false },
        )
    }
}

@Composable
private fun CompactOriginSelectorPill(
    selectedLineCode: String,
    origin: StationEntity?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
            .tactileClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrainLineIcon(
                lineCode = origin?.lineCode ?: selectedLineCode,
                size = 24.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ORIGIN",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = TrenCheckColors.InactiveNavContent,
                    maxLines = 1,
                    softWrap = false,
                )
                AnimatedContent(
                    targetState = origin?.name ?: "Select origin",
                    transitionSpec = { TrenCheckMotion.contentTransitionSpec() },
                    label = "fares_origin_pill_name",
                ) { stationName ->
                    Text(
                        text = stationName,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Change",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                softWrap = false,
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TrenCheckColors.PureWhite,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ActiveOriginStationCard(
    station: StationEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtitle = remember(station.id, station.transferNote, station.segmentNote) {
        when {
            station.transferNote != null -> "↔ ${station.transferNote}"
            station.segmentNote != null -> station.segmentNote
            else -> null
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ActiveOriginCardShape)
            .background(ActiveOriginCardSurface)
            .border(1.5.dp, TrenCheckColors.PureWhite, ActiveOriginCardShape)
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrainLineIcon(
            lineCode = station.lineCode,
            size = 26.dp,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = station.name,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                softWrap = false,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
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

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            shape = CircleShape,
            color = TrenCheckColors.PureWhite,
        ) {
            Text(
                text = "ORIGIN",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = TrenCheckColors.PureBlack,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun DestinationFareRow(
    row: StationFareRow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stopsLabel = "${row.stopCount} ${if (row.stopCount == 1) "stop" else "stops"}"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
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
                lineHeight = 20.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stopsLabel,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TrenCheckColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (row.destination.transferNote != null) {
                Spacer(modifier = Modifier.height(4.dp))
                TransferHubPill(transferTarget = row.destination.transferNote)
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        RollingFareText(fareCentavos = row.fareCentavos)
    }
}

@Composable
private fun ContinuousSchematicMapRow(
    row: StationFareRow,
    isFirst: Boolean,
    isLast: Boolean,
    isOrigin: Boolean,
    showBottomDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTransfer = row.destination.transferStationId != null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Continuous unbroken vertical rail line & schematic station node
        Canvas(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight(),
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val lineStroke = 2.dp.toPx()

            when {
                isFirst && isLast -> Unit
                isFirst -> {
                    drawLine(
                        color = TrenCheckColors.PureWhite,
                        start = Offset(cx, cy),
                        end = Offset(cx, size.height),
                        strokeWidth = lineStroke,
                    )
                }
                isLast -> {
                    drawLine(
                        color = TrenCheckColors.PureWhite,
                        start = Offset(cx, 0f),
                        end = Offset(cx, cy),
                        strokeWidth = lineStroke,
                    )
                }
                else -> {
                    drawLine(
                        color = TrenCheckColors.PureWhite,
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = lineStroke,
                    )
                }
            }

            when {
                isOrigin -> {
                    // Active Origin: solid #FFFFFF 12.dp circle
                    drawCircle(
                        color = TrenCheckColors.PureWhite,
                        radius = 6.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }
                isTransfer -> {
                    // Transfer Hub: concentric target node (13.dp outer ring + 5.dp inner dot)
                    val outerRadius = 6.5.dp.toPx()
                    drawCircle(
                        color = TrenCheckColors.PureBlack,
                        radius = outerRadius,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = TrenCheckColors.PureWhite,
                        radius = outerRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                    drawCircle(
                        color = TrenCheckColors.PureWhite,
                        radius = 2.5.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }
                else -> {
                    // Standard Station: 10.dp #000000 circle with 2.dp #FFFFFF stroke
                    val radius = 5.dp.toPx()
                    drawCircle(
                        color = TrenCheckColors.PureBlack,
                        radius = radius,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = TrenCheckColors.PureWhite,
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right station card / destination row aligned with node center
        Column(modifier = Modifier.weight(1f)) {
            if (isOrigin) {
                Box(modifier = Modifier.padding(vertical = 4.dp)) {
                    ActiveOriginStationCard(
                        station = row.destination,
                        onClick = onClick,
                    )
                }
            } else {
                DestinationFareRow(
                    row = row,
                    onClick = onClick,
                )
                if (showBottomDivider) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = TrenCheckColors.SubtleDivider,
                    )
                }
            }
        }
    }
}

@Composable
private fun RollingFareText(
    fareCentavos: Long,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = fareCentavos,
        transitionSpec = {
            TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
        },
        label = "fares_row_rolling_fare",
        modifier = modifier,
    ) { centavos ->
        Text(
            text = BeepCardEntity.formatPesoFromCentavos(centavos),
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = TrenCheckColors.PureWhite,
            maxLines = 1,
            softWrap = false,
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
            .background(FilterPillSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = "↔ $transferTarget",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = TrenCheckColors.SecondaryText,
            maxLines = 1,
            softWrap = false,
        )
    }
}
