package com.trencheck.app.ui.fares

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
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
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.ui.components.OriginLineStationPickerSheet
import com.trencheck.app.ui.components.SegmentedPillOption
import com.trencheck.app.ui.components.SegmentedPillToggle
import com.trencheck.app.ui.components.StationPickerModalSheet
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable

private val FARES_RAIL_LINES = listOf("LRT-1", "LRT-2", "MRT-3")
private val ActiveOriginCardShape = RoundedCornerShape(16.dp)
private val MapRouteCardShape = RoundedCornerShape(22.dp)
private val OriginMicroLabelColor = Color(0xFF94A3B8)
private val FlatFaresControlFill = Color(0xFF141414)
private val FlatFaresControlBorder = Color(0xFF2E2E2E)
private val MapRouteSubtitleColor = Color(0xFFA3A3A3)
private val TransferPillFill = Color(0xFF141414)
private val TransferPillBorder = Color(0xFF2E2E2E)

@Composable
fun FaresScreen(
    viewModel: FaresViewModel,
    onViewStationGate: (String) -> Unit = {},
    onOpenInRide: (originStationId: String, destinationStationId: String?, ticketMode: TicketMode) -> Unit = { _, _, _ -> },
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
            SegmentedPillOption(label = "List"),
            SegmentedPillOption(label = "Map"),
        )
    }
    val lineOptions = remember {
        FARES_RAIL_LINES.map { code ->
            SegmentedPillOption(
                label = code,
                leadingIcon = { TrainLineIcon(lineCode = code, size = 20.dp) },
            )
        }
    }
    val selectedLineIndex = FARES_RAIL_LINES.indexOf(uiState.selectedLineCode).coerceAtLeast(0)
    val ticketOptions = remember {
        listOf(
            SegmentedPillOption(label = "Stored Value"),
            SegmentedPillOption(label = "Single Journey"),
        )
    }

    val isMapMode = uiState.viewMode == FaresViewMode.MAP
    val displayedOrigin = if (isMapMode) {
        uiState.mapOriginStation ?: uiState.originStation
    } else {
        uiState.originStation
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding(),
    ) {
        // Top Header + Controls (20.dp horizontal padding)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Compact Header Row (48.dp height) + List | Map Flat Toggle (40.dp)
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
                        text = if (isMapMode) {
                            "Tap stations on map to plan route"
                        } else {
                            "Tap any station to set origin"
                        },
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

                SegmentedPillToggle(
                    options = viewModeOptions,
                    selectedIndex = if (uiState.viewMode == FaresViewMode.LIST) 0 else 1,
                    onSelect = { idx ->
                        viewModel.onSelectViewMode(if (idx == 0) FaresViewMode.LIST else FaresViewMode.MAP)
                    },
                    modifier = Modifier.width(128.dp),
                    compact = true,
                    height = 40.dp,
                )
            }

            // 2. LRT-1 | LRT-2 | MRT-3 Line Selector (shown in List mode; Map displays all 3 lines simultaneously)
            AnimatedVisibility(
                visible = !isMapMode,
                enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    SegmentedPillToggle(
                        options = lineOptions,
                        selectedIndex = selectedLineIndex,
                        onSelect = { idx -> viewModel.onSelectLine(FARES_RAIL_LINES[idx]) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 3. Fare Type & Ticket Mode Flat Filter Row (42.dp visual height, 8.dp horizontal gap)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left Pill (REGULAR ⇄ / 50% DISC ⇄): 42.dp visual height inside 48.dp min touch target
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .tactileClickable(role = Role.Button) {
                            discountFlipTarget += 180f
                            viewModel.onToggleCommuterType()
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(CircleShape)
                            .background(FlatFaresControlFill)
                            .border(1.dp, FlatFaresControlBorder, CircleShape)
                            .animateContentSize(
                                animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f),
                            )
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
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
                                fontSize = 12.sp,
                                letterSpacing = 0.2.sp,
                                color = TrenCheckColors.PureWhite,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Text(
                                text = "⇄",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = TrenCheckColors.PureWhite,
                                modifier = Modifier.graphicsLayer {
                                    rotationY = discountFlip
                                },
                            )
                        }
                    }
                }

                // Right Toggle (Stored Value | Single Journey): 42.dp height flat floating-capsule toggle
                SegmentedPillToggle(
                    options = ticketOptions,
                    selectedIndex = if (uiState.ticketMode == TicketMode.BEEP_CARD) 0 else 1,
                    onSelect = { idx ->
                        viewModel.onSelectTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
                    },
                    modifier = Modifier.weight(1f),
                    height = 42.dp,
                )
            }

            // 3.dp bottom touch margin + 5.dp spacer = 8.dp visual top gap above ORIGIN selector pill
            Spacer(modifier = Modifier.height(5.dp))

            // 4. ORIGIN Station Selector Flat Pill (54.dp height)
            CompactOriginSelectorPill(
                selectedLineCode = displayedOrigin?.lineCode ?: uiState.selectedLineCode,
                origin = displayedOrigin,
                onClick = { showOriginPickerSheet = true },
            )

            Spacer(modifier = Modifier.height(6.dp))
        }

        // 5. Crossfade between Divider-Free List and Offline Interactive Dark Metro Manila Geo Map
        Crossfade(
            targetState = uiState.viewMode,
            animationSpec = tween(200),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "fares_list_map_crossfade",
        ) { mode ->
            when (mode) {
                FaresViewMode.LIST -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 108.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(
                            items = uiState.fareRows,
                            key = { row -> row.destination.id },
                            contentType = { row ->
                                if (row.destination.id == uiState.originStationId) "origin_card" else "fare_row"
                            },
                        ) { row ->
                            val isOrigin = row.destination.id == uiState.originStationId

                            Box(modifier = Modifier.animateItem()) {
                                if (isOrigin) {
                                    ActiveOriginStationCard(
                                        station = row.destination,
                                        onClick = { viewModel.onTapStationRow(row.destination.id) },
                                    )
                                } else {
                                    DestinationFareRow(
                                        row = row,
                                        onClick = { viewModel.onTapStationRow(row.destination.id) },
                                    )
                                }
                            }
                        }
                    }
                }

                FaresViewMode.MAP -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        InteractiveRailGeoMap(
                            allStations = uiState.allStations,
                            originStationId = uiState.mapOriginStationId,
                            destinationStationId = uiState.mapDestinationStationId,
                            resolvedRoute = uiState.resolvedMapFare,
                            onTapStation = viewModel::onTapMapStation,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Glassmorphic Bottom Route & Fare Card anchored above 66.dp Floating Nav Bar
                        val selectedOrigin = uiState.mapOriginStation
                        androidx.compose.animation.AnimatedVisibility(
                            visible = selectedOrigin != null,
                            enter = slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180)),
                            exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(start = 16.dp, end = 16.dp, bottom = 84.dp),
                        ) {
                            selectedOrigin?.let { origin ->
                                MapRouteGlassCard(
                                    origin = origin,
                                    destination = uiState.mapDestinationStation,
                                    resolvedFare = uiState.resolvedMapFare,
                                    ticketMode = uiState.ticketMode,
                                    commuterType = uiState.commuterType,
                                    onClear = viewModel::onClearMapRoute,
                                    onOpenInRide = {
                                        onOpenInRide(
                                            origin.id,
                                            uiState.mapDestinationStation?.id,
                                            uiState.ticketMode,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOriginPickerSheet) {
        if (isMapMode) {
            StationPickerModalSheet(
                title = "Select Map Origin",
                stations = uiState.allStations,
                selectedStationId = uiState.mapOriginStationId ?: uiState.originStationId,
                onSelectStation = { station ->
                    viewModel.onSelectOriginStation(station.id)
                    showOriginPickerSheet = false
                },
                onDismiss = { showOriginPickerSheet = false },
            )
        } else {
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
}

@Composable
private fun MapRouteGlassCard(
    origin: StationEntity,
    destination: StationEntity?,
    resolvedFare: ResolvedTripFare?,
    ticketMode: TicketMode,
    commuterType: CommuterType,
    onClear: () -> Unit,
    onOpenInRide: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = MapRouteCardShape)
            .animateContentSize(animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f))
            .padding(14.dp),
    ) {
        if (destination == null || resolvedFare == null) {
            // State A: Only Origin Selected
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrainLineIcon(lineCode = origin.lineCode, size = 24.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = origin.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tap any destination station on the map",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MapRouteSubtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .tactileClickable(role = Role.Button, onClick = onOpenInRide),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(FlatFaresControlFill)
                            .border(1.dp, FlatFaresControlBorder, CircleShape)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Open in Ride",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        } else {
            // State B: Both Origin & Destination Selected
            val stopsLabel = "${resolvedFare.stopCount} ${if (resolvedFare.stopCount == 1) "stop" else "stops"}"
            val ticketLabel = when (ticketMode) {
                TicketMode.BEEP_CARD -> "Stored Value"
                TicketMode.SJT -> "Single Journey"
            }
            val discountLabel = when (commuterType) {
                CommuterType.REGULAR -> "Regular"
                CommuterType.DISCOUNTED -> "50% Disc"
            }
            val transfer = resolvedFare.transferBreakdown
            val routeSubtitle = if (transfer != null) {
                "2 trains · Transfer at ${transfer.hubName}"
            } else {
                "$stopsLabel · $ticketLabel · $discountLabel"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        TrainLineIcon(lineCode = origin.lineCode, size = 18.dp)
                        Text(
                            text = origin.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = "→",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MapRouteSubtitleColor,
                        )
                        TrainLineIcon(lineCode = destination.lineCode, size = 18.dp)
                        Text(
                            text = destination.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 19.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = routeSubtitle,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MapRouteSubtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                AnimatedContent(
                    targetState = resolvedFare.finalFareCentavos,
                    transitionSpec = {
                        TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
                    },
                    label = "map_route_card_fare_roll",
                ) { centavos ->
                    Text(
                        text = BeepCardEntity.formatPesoFromCentavos(centavos),
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        letterSpacing = (-0.4).sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Flat Action Row (8.dp gap): Clear + Open in Ride ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(FlatFaresControlFill)
                        .border(1.dp, FlatFaresControlBorder, CircleShape)
                        .tactileClickable(role = Role.Button, onClick = onClear)
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Clear",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(TrenCheckColors.PureWhite)
                        .tactileClickable(role = Role.Button, onClick = onOpenInRide)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Open in Ride →",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 0.2.sp,
                        color = TrenCheckColors.PureBlack,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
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
            .height(54.dp)
            .clip(CircleShape)
            .background(FlatFaresControlFill)
            .border(1.dp, FlatFaresControlBorder, CircleShape)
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
                size = 26.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ORIGIN",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    letterSpacing = 0.6.sp,
                    color = OriginMicroLabelColor,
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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
                fontSize = 13.sp,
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
            .smokedDarkGlass(shape = ActiveOriginCardShape)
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
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = RailGlassColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(TrenCheckColors.PureWhite)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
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
                overflow = TextOverflow.Ellipsis,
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
            .background(TransferPillFill)
            .border(1.dp, TransferPillBorder, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = "↔ $transferTarget",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = RailGlassColors.SecondaryText,
            maxLines = 1,
            softWrap = false,
        )
    }
}
