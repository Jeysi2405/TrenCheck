package com.trencheck.app.ui.gates

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable

private val GateCardShape = RoundedCornerShape(18.dp)
private val DirectionSubCardShape = RoundedCornerShape(12.dp)
private val ExpandedGateCardSurface = Color(0xFF141414)
private val ExpandedGateCardBorder = Color(0xFF383838)
private val DirectionSubCardSurface = Color(0xFF0A0A0A)
private val DirectionSubCardBorder = Color(0xFF262626)
private val TransferStepBodyText = Color(0xFFE5E5E5)

@Composable
fun GatesScreen(
    viewModel: GatesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var manuallyExpandedStationIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var manuallyCollapsedStationIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val isSearching = uiState.searchQuery.isNotBlank()
    val showTransfers = (
        uiState.selectedFilter == GateFilter.ALL ||
            uiState.selectedFilter == GateFilter.TRANSFERS ||
            isSearching
        ) && uiState.interchangeGuides.isNotEmpty()
    val autoExpandTransfers = uiState.selectedFilter == GateFilter.TRANSFERS || isSearching

    fun isStationExpanded(stationId: String): Boolean {
        return if (isSearching) {
            stationId !in manuallyCollapsedStationIds
        } else {
            stationId in manuallyExpandedStationIds
        }
    }

    fun toggleStationExpanded(stationId: String) {
        if (isSearching) {
            manuallyCollapsedStationIds = if (stationId in manuallyCollapsedStationIds) {
                manuallyCollapsedStationIds - stationId
            } else {
                manuallyCollapsedStationIds + stationId
            }
        } else {
            manuallyExpandedStationIds = if (stationId in manuallyExpandedStationIds) {
                manuallyExpandedStationIds - stationId
            } else {
                manuallyExpandedStationIds + stationId
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Compact Header (48.dp min height)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Gates & Transfers",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Street-side entrances and line interchange walks",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TrenCheckColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Pill-Rounded Search Bar (CircleShape, 46.dp height)
        GatesPillSearchBar(
            value = uiState.searchQuery,
            onValueChange = { next ->
                if (next.isEmpty()) {
                    manuallyCollapsedStationIds = emptySet()
                }
                viewModel.onSearchQueryChange(next)
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Non-Clipping 5-Pill Filter Row (All | LRT-1 | LRT-2 | MRT-3 | Transfers)
        GatesFilterPillRow(
            selectedFilter = uiState.selectedFilter,
            onSelectFilter = viewModel::onSelectFilter,
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 4. Unified Scrollable Content (Transfers + Flat-to-Elevated Station Entrances)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(top = 8.dp, bottom = 108.dp),
        ) {
            if (showTransfers) {
                item(key = "section_transfers") {
                    Text(
                        text = "CROSS-LINE TRANSFER GUIDES (${uiState.interchangeGuides.size})",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = TrenCheckColors.InactiveNavContent,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                items(
                    items = uiState.interchangeGuides,
                    key = { it.id },
                ) { transfer ->
                    InterchangeGuideCard(
                        guide = transfer,
                        defaultExpanded = autoExpandTransfers,
                        modifier = Modifier
                            .animateItem()
                            .padding(bottom = 10.dp),
                    )
                }
            }

            if (uiState.gateGuides.isNotEmpty()) {
                item(key = "section_station_gates") {
                    Text(
                        text = "STATION ENTRANCES (${uiState.gateGuides.size})",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = TrenCheckColors.InactiveNavContent,
                        modifier = Modifier.padding(
                            top = if (showTransfers) 8.dp else 0.dp,
                            bottom = 6.dp,
                        ),
                    )
                }

                itemsIndexed(
                    items = uiState.gateGuides,
                    key = { _, gate -> gate.stationId },
                ) { index, gate ->
                    val expanded = isStationExpanded(gate.stationId)
                    val nextExpanded = uiState.gateGuides
                        .getOrNull(index + 1)
                        ?.let { isStationExpanded(it.stationId) } == true

                    StationGateRowItem(
                        gate = gate,
                        formerName = uiState.formerNamesByStationId[gate.stationId],
                        expanded = expanded,
                        showBottomDivider = !expanded && !nextExpanded && index < uiState.gateGuides.lastIndex,
                        onToggle = { toggleStationExpanded(gate.stationId) },
                        modifier = Modifier.animateItem(),
                    )
                }
            } else if (!showTransfers) {
                item(key = "empty_gates") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No matching station, exit, or landmark.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = TrenCheckColors.SecondaryText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GatesPillSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(160),
        label = "gates_search_border_color",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "gates_search_border_width",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(TrenCheckColors.CardSurface)
            .border(borderWidth, borderColor, CircleShape)
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = TrenCheckColors.InactiveNavContent,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text(
                    text = "Search station, exit, or landmark",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = TrenCheckColors.InactiveNavContent,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TrenCheckColors.PureWhite,
                ),
                cursorBrush = SolidColor(TrenCheckColors.PureWhite),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused },
            )
        }

        AnimatedVisibility(
            visible = value.isNotEmpty(),
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(100)),
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .tactileClickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun GatesFilterPillRow(
    selectedFilter: GateFilter,
    onSelectFilter: (GateFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Fit all 5 pills cleanly on standard phone widths without clipping "Transfers",
        // while keeping horizontalScroll as a safe fallback for ultra-narrow (< 340.dp) viewports.
        val isCompactWidth = maxWidth < 350.dp
        val spacing = if (isCompactWidth) 5.dp else 6.dp
        val iconPillPadding = if (isCompactWidth) 7.dp else 9.dp
        val textPillPadding = if (isCompactWidth) 10.dp else 12.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GateFilter.entries.forEach { filter ->
                val lineLogoCode = when (filter) {
                    GateFilter.LRT_1 -> "LRT-1"
                    GateFilter.LRT_2 -> "LRT-2"
                    GateFilter.MRT_3 -> "MRT-3"
                    else -> null
                }
                GateFilterPill(
                    label = filter.label,
                    lineLogoCode = lineLogoCode,
                    selected = selectedFilter == filter,
                    horizontalPadding = if (lineLogoCode != null) iconPillPadding else textPillPadding,
                    onClick = { onSelectFilter(filter) },
                )
            }
        }
    }
}

@Composable
private fun GateFilterPill(
    label: String,
    lineLogoCode: String?,
    selected: Boolean,
    horizontalPadding: Dp,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface,
        animationSpec = tween(180),
        label = "gate_filter_bg_$label",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(180),
        label = "gate_filter_border_$label",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        animationSpec = tween(180),
        label = "gate_filter_text_$label",
    )

    Box(
        modifier = Modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .semantics { this.selected = selected }
            .tactileClickable(role = Role.Tab, pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (lineLogoCode != null) {
                TrainLineIcon(lineCode = lineLogoCode, size = 16.dp)
            }
            Text(
                text = label,
                fontFamily = UrbanistFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
                color = textColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun InterchangeGuideCard(
    guide: InterchangeGuide,
    defaultExpanded: Boolean,
    modifier: Modifier = Modifier,
) {
    var expanded by remember(guide.id, defaultExpanded) { mutableStateOf(defaultExpanded) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "interchange_chevron_${guide.id}",
    )

    val lineCodes = remember(guide.linesLabel) {
        guide.linesLabel.split("↔").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val lineA = lineCodes.getOrNull(0) ?: "LRT-1"
    val lineB = lineCodes.getOrNull(1) ?: "LRT-2"
    val formattedTitle = remember(guide.title) {
        guide.title.replace("Center-Cubao", "Center–Cubao")
    }
    val formattedWalkTime = remember(guide.walkingTime) {
        guide.walkingTime.replace("-", "–")
    }
    val collapsedSummary = remember(guide.id, guide.note) {
        when (guide.id) {
            "TRANSFER-DJO-REC" -> "Covered elevated footbridge · Separate tap-in required"
            "TRANSFER-CUBAO" -> "Farmers Plaza & Gateway Mall walkway · Separate tap-in"
            "TRANSFER-EDS-TAF" -> "Metropoint Mall overhead footbridge · Separate tap-in"
            else -> guide.note
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(GateCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, GateCardShape)
            .tactileClickable(role = Role.Button, pressedScale = 0.985f) {
                expanded = !expanded
            }
            .padding(14.dp),
    ) {
        // Top Row: Dual rail line badge on left, walk-time pill + 180° chevron on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = TrenCheckColors.SelectedCardSurface,
                border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TrainLineIcon(lineCode = lineA, size = 14.dp)
                    Text(
                        text = lineA,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = "↔",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = TrenCheckColors.SecondaryText,
                    )
                    TrainLineIcon(lineCode = lineB, size = 14.dp)
                    Text(
                        text = lineB,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = TrenCheckColors.SelectedCardSurface,
                ) {
                    Text(
                        text = formattedWalkTime,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = TrenCheckColors.SecondaryText,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = formattedTitle,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            color = TrenCheckColors.PureWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        AnimatedVisibility(
            visible = !expanded,
            enter = expandVertically(tween(160)) + fadeIn(tween(140)),
            exit = shrinkVertically(tween(140)) + fadeOut(tween(100)),
        ) {
            Text(
                text = collapsedSummary,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TrenCheckColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
        ) {
            Column {
                Spacer(modifier = Modifier.height(10.dp))

                guide.steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${index + 1}.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Text(
                            text = step,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TransferStepBodyText,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = guide.note,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StationGateRowItem(
    gate: GateGuideEntity,
    formerName: String?,
    expanded: Boolean,
    showBottomDivider: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "gate_chevron_${gate.stationId}",
    )
    val cardBg by animateColorAsState(
        targetValue = if (expanded) ExpandedGateCardSurface else Color.Transparent,
        animationSpec = tween(200),
        label = "gate_row_bg_${gate.stationId}",
    )
    val cardBorder by animateColorAsState(
        targetValue = if (expanded) ExpandedGateCardBorder else Color.Transparent,
        animationSpec = tween(200),
        label = "gate_row_border_${gate.stationId}",
    )

    val formattedName = remember(gate.stationName) {
        gate.stationName
            .replace("Center-Cubao", "Center–Cubao")
            .replace("Redemptorist-Aseana", "Redemptorist–Aseana")
    }
    val landmarkList = remember(gate.landmarks) {
        gate.landmarks
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
    val isSharedSingleEntrance = remember(gate.boundAEntrance, gate.boundBEntrance) {
        gate.boundAEntrance.trim().equals(gate.boundBEntrance.trim(), ignoreCase = true)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (expanded) 4.dp else 0.dp)
                .clip(GateCardShape)
                .background(cardBg)
                .border(1.dp, cardBorder, GateCardShape)
                .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onToggle)
                .padding(
                    horizontal = if (expanded) 14.dp else 2.dp,
                    vertical = if (expanded) 14.dp else 10.dp,
                ),
        ) {
            // Header Row (Collapsed flat row >= 58.dp minHeight / Elevated card header when expanded)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = if (expanded) 34.dp else 38.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrainLineIcon(
                    lineCode = gate.lineCode,
                    size = 26.dp,
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formattedName,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (formerName != null) {
                        Text(
                            text = formerName,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = TrenCheckColors.InactiveNavContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (gate.isTransferHub) {
                        Surface(
                            shape = CircleShape,
                            color = TrenCheckColors.PureWhite,
                        ) {
                            Text(
                                text = "TRANSFER",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 0.4.sp,
                                color = TrenCheckColors.PureBlack,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = gate.lineCode,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = TrenCheckColors.SecondaryText,
                        maxLines = 1,
                        softWrap = false,
                    )

                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = if (expanded) TrenCheckColors.PureWhite else TrenCheckColors.InactiveNavContent,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation },
                    )
                }
            }

            // Expanded Directional Entrances + Crossover Rule + Landmark Chips
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    if (isSharedSingleEntrance) {
                        DirectionEntranceSubCard(
                            label = "SHARED / OVERPASS CONCOURSE",
                            entrance = gate.boundAEntrance,
                        )
                    } else {
                        DirectionEntranceSubCard(
                            label = gate.boundALabel.uppercase(),
                            entrance = gate.boundAEntrance,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DirectionEntranceSubCard(
                            label = gate.boundBLabel.uppercase(),
                            entrance = gate.boundBEntrance,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Crossover Rule Banner
                    Text(
                        text = gate.concourseNote,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = TrenCheckColors.PureWhite,
                    )

                    if (landmarkList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            landmarkList.forEach { landmark ->
                                Surface(
                                    shape = CircleShape,
                                    color = TrenCheckColors.SelectedCardSurface,
                                    border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
                                ) {
                                    Text(
                                        text = landmark,
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        color = TrenCheckColors.SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showBottomDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = TrenCheckColors.SubtleDivider,
            )
        }
    }
}

@Composable
private fun DirectionEntranceSubCard(
    label: String,
    entrance: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DirectionSubCardShape)
            .background(DirectionSubCardSurface)
            .border(1.dp, DirectionSubCardBorder, DirectionSubCardShape)
            .padding(10.dp),
    ) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            letterSpacing = 0.6.sp,
            color = TrenCheckColors.InactiveNavContent,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = entrance,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TrenCheckColors.PureWhite,
        )
    }
}
