package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.ui.ride.SyncBalanceSheet
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.RailGlassPalette
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.frostedWhiteGlass
import com.trencheck.app.ui.theme.railGlassSheetSurface
import com.trencheck.app.ui.theme.rememberAnimatedOptionalRailGlassPalette
import com.trencheck.app.ui.theme.rememberAnimatedRailGlassPalette
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.smokedDarkGlassSheet
import com.trencheck.app.ui.theme.tactileClickable
import java.util.Locale

private val LINE_FILTERS = listOf(null, "LRT-1", "LRT-2", "MRT-3")
private val SheetTrackSurface = Color(0xFF0A0A0A)
private val SmokedSheetDragHandleColor = Color(0x4DFFFFFF)
private val SmokedSheetSearchSurface = Color(0x80121419)
private val SmokedSheetSearchBorder = Color(0x24FFFFFF)
private val SmokedSheetSearchFocusedBorder = Color(0x66FFFFFF)
private val SelectedRowShape = RoundedCornerShape(14.dp)

@Composable
fun CompactSheetSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    glassPalette: RailGlassPalette? = null,
    useSmokedDarkGlass: Boolean = false,
) {
    var isFocused by remember { mutableStateOf(false) }
    val unfocusedBorder = when {
        useSmokedDarkGlass -> SmokedSheetSearchBorder
        glassPalette != null -> glassPalette.innerBorder
        else -> TrenCheckColors.HairlineBorder
    }
    val focusedBorder = when {
        useSmokedDarkGlass -> SmokedSheetSearchFocusedBorder
        glassPalette != null -> glassPalette.specularBorderStart
        else -> TrenCheckColors.PureWhite
    }
    val containerFill = when {
        useSmokedDarkGlass -> SmokedSheetSearchSurface
        glassPalette != null -> glassPalette.innerSurface
        else -> SheetTrackSurface
    }
    val mutedTint = if (useSmokedDarkGlass || glassPalette != null) {
        RailGlassColors.MicroLabelText
    } else {
        TrenCheckColors.SecondaryText
    }
    val clearButtonFill = when {
        useSmokedDarkGlass -> Color(0x26FFFFFF)
        glassPalette != null -> glassPalette.glassBaseTop
        else -> TrenCheckColors.SelectedCardSurface
    }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) focusedBorder else unfocusedBorder,
        animationSpec = tween(160),
        label = "search_bar_border_color",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "search_bar_border_width",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(CircleShape)
            .background(containerFill)
            .border(borderWidth, borderColor, CircleShape)
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = mutedTint,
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
                    color = mutedTint,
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
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 38.dp, minHeight = 38.dp)
                    .tactileClickable(role = Role.Button) { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(26.dp),
                    shape = CircleShape,
                    color = clearButtonFill,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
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
    glassPalette: RailGlassPalette? = null,
    useSmokedDarkGlass: Boolean = false,
    applyOuterPadding: Boolean = true,
) {
    val rowSurfaceModifier = when {
        isSelected && useSmokedDarkGlass -> Modifier.smokedDarkGlass(shape = SelectedRowShape)
        isSelected && glassPalette != null -> Modifier
            .clip(SelectedRowShape)
            .background(glassPalette.glassBaseTop)
            .border(1.dp, glassPalette.specularBorderStart, SelectedRowShape)
        isSelected -> Modifier
            .clip(SelectedRowShape)
            .background(TrenCheckColors.SelectedCardSurface)
        else -> Modifier.clip(SelectedRowShape)
    }
    val subtitleColor = if (useSmokedDarkGlass || glassPalette != null) {
        RailGlassColors.SecondaryText
    } else {
        TrenCheckColors.SecondaryText
    }
    val pillFill = when {
        useSmokedDarkGlass -> SmokedSheetSearchSurface
        glassPalette != null -> glassPalette.innerSurface
        else -> SheetTrackSurface
    }
    val pillBorder = when {
        useSmokedDarkGlass -> SmokedSheetSearchBorder
        glassPalette != null -> glassPalette.innerBorder
        else -> TrenCheckColors.HairlineBorder
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (applyOuterPadding) {
                    Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                } else {
                    Modifier
                },
            )
            .defaultMinSize(minHeight = 58.dp)
            .then(rowSurfaceModifier)
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (showLinePill || showLineTag) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillFill)
                    .border(1.dp, pillBorder, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = station.lineCode,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp,
                    color = subtitleColor,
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
 * Strict single-line Origin station picker sheet ("Select [Line] Origin") with zero cross-line tabs,
 * synced to the active train line's dark tinted glassmorphism palette.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginLineStationPickerSheet(
    lineCode: String,
    stations: List<StationEntity>,
    selectedStationId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
    glassPalette: RailGlassPalette = rememberAnimatedRailGlassPalette(lineCode),
    useSmokedDarkGlass: Boolean = false,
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
        containerColor = Color.Transparent,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .then(
                    if (useSmokedDarkGlass) {
                        Modifier.smokedDarkGlassSheet(shape = TrenCheckBottomSheetShape)
                    } else {
                        Modifier.railGlassSheetSurface(
                            palette = glassPalette,
                            shape = TrenCheckBottomSheetShape,
                        )
                    },
                )
                .imePadding(),
        ) {
            MonochromeSheetDragHandle(
                handleColor = if (useSmokedDarkGlass) {
                    SmokedSheetDragHandleColor
                } else {
                    glassPalette.specularBorderStart.copy(alpha = 0.55f)
                },
            )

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
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                        modifier = Modifier.weight(1f),
                    )
                    if (useSmokedDarkGlass) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .tactileClickable(role = Role.Button, onClick = onDismiss),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .smokedDarkGlass(shape = CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = TrenCheckColors.PureWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else {
                        MonochromeSheetCloseButton(
                            onClick = onDismiss,
                            containerColor = glassPalette.innerSurface,
                            borderColor = glassPalette.innerBorder,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search $lineCode station or code",
                    glassPalette = if (useSmokedDarkGlass) null else glassPalette,
                    useSmokedDarkGlass = useSmokedDarkGlass,
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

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
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = RailGlassColors.SecondaryText,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(
                        items = filtered,
                        key = { it.id },
                        contentType = { "station_sheet_row" },
                    ) { station ->
                        FlatStationSheetRow(
                            station = station,
                            isSelected = station.id == selectedStationId,
                            showLineTag = false,
                            glassPalette = if (useSmokedDarkGlass) null else glassPalette,
                            useSmokedDarkGlass = useSmokedDarkGlass,
                            applyOuterPadding = false,
                            onClick = {
                                onSelectStation(station)
                                onDismiss()
                            },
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
 * - Includes compact CircleShape pill filter below search: [activeLineCode] | All Lines.
 * - Typing any search query automatically searches across all 51 stations, surfacing
 *   cross-line matches with clear line pills (LRT-1, LRT-2, MRT-3).
 * - Synced to the active train line's dark tinted glassmorphism palette.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationStationPickerSheet(
    activeLineCode: String,
    allStations: List<StationEntity>,
    selectedStationId: String?,
    onSelectStation: (StationEntity) -> Unit,
    onDismiss: () -> Unit,
    glassPalette: RailGlassPalette = rememberAnimatedRailGlassPalette(activeLineCode),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAllLines by remember(activeLineCode) { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val trimmedQuery = searchQuery.trim()
    val isCrossLineView = showAllLines || trimmedQuery.isNotEmpty()

    val filterOptions = remember(activeLineCode) {
        listOf(
            SlidingSegmentOption(
                label = activeLineCode,
                leadingIcon = { TrainLineIcon(lineCode = activeLineCode, size = 16.dp) },
            ),
            SlidingSegmentOption(label = "All Lines"),
        )
    }

    val filtered = remember(allStations, activeLineCode, showAllLines, trimmedQuery) {
        val query = trimmedQuery.lowercase(Locale.ROOT)
        if (query.isNotEmpty()) {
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
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = Color.Transparent,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .railGlassSheetSurface(
                    palette = glassPalette,
                    shape = TrenCheckBottomSheetShape,
                )
                .imePadding(),
        ) {
            MonochromeSheetDragHandle(
                handleColor = glassPalette.specularBorderStart.copy(alpha = 0.55f),
            )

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
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                        modifier = Modifier.weight(1f),
                    )
                    MonochromeSheetCloseButton(
                        onClick = onDismiss,
                        containerColor = glassPalette.innerSurface,
                        borderColor = glassPalette.innerBorder,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search station, former name, or code",
                    glassPalette = glassPalette,
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Compact CircleShape pill filter: [Active Line] | All Lines
                SlidingPillSegmentedControl(
                    options = filterOptions,
                    selectedIndex = if (isCrossLineView) 1 else 0,
                    onSelect = { idx ->
                        if (idx == 0) {
                            showAllLines = false
                            searchQuery = ""
                        } else {
                            showAllLines = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 38.dp,
                    trackColor = glassPalette.innerSurface,
                    trackBorderColor = glassPalette.innerBorder,
                    selectedTextColor = glassPalette.activePillText,
                    unselectedTextColor = RailGlassColors.SecondaryText,
                    cellSpacing = 6.dp,
                    fontSizeSp = 12,
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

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
                        color = RailGlassColors.SecondaryText,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(
                        items = filtered,
                        key = { it.id },
                        contentType = { "station_sheet_row" },
                    ) { station ->
                        FlatStationSheetRow(
                            station = station,
                            isSelected = station.id == selectedStationId,
                            showLineTag = false,
                            showLinePill = isCrossLineView,
                            glassPalette = glassPalette,
                            applyOuterPadding = false,
                            onClick = {
                                onSelectStation(station)
                                onDismiss()
                            },
                        )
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
    onClearSelection: (() -> Unit)? = null,
    clearActionLabel: String = "Clear Home Station",
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedLine by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val activeGlassPalette = rememberAnimatedOptionalRailGlassPalette(selectedLine)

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
        containerColor = Color.Transparent,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .railGlassSheetSurface(
                    palette = activeGlassPalette,
                    shape = TrenCheckBottomSheetShape,
                )
                .imePadding(),
        ) {
            MonochromeSheetDragHandle(
                handleColor = if (selectedLine == null) {
                    SmokedSheetDragHandleColor
                } else {
                    activeGlassPalette.specularBorderStart.copy(alpha = 0.55f)
                },
            )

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
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                        modifier = Modifier.weight(1f),
                    )
                    MonochromeSheetCloseButton(
                        onClick = onDismiss,
                        containerColor = activeGlassPalette.innerSurface,
                        borderColor = activeGlassPalette.innerBorder,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                CompactSheetSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(40) },
                    placeholder = "Search station, former name, or code",
                    glassPalette = activeGlassPalette,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LINE_FILTERS.forEach { lineCode ->
                        val isSelected = selectedLine == lineCode
                        val pillText by animateColorAsState(
                            targetValue = if (isSelected) {
                                activeGlassPalette.activePillText
                            } else {
                                RailGlassColors.SecondaryText
                            },
                            animationSpec = tween(160),
                            label = "picker_filter_text_${lineCode ?: "all"}",
                        )
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.frostedWhiteGlass(shape = CircleShape, borderWidth = 1.dp)
                                    } else {
                                        Modifier.smokedDarkGlass(shape = CircleShape, borderWidth = 1.dp)
                                    },
                                )
                                .tactileClickable(role = Role.Tab) { selectedLine = lineCode }
                                .padding(horizontal = if (lineCode != null) 10.dp else 13.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (lineCode != null) {
                                    TrainLineIcon(lineCode = lineCode, size = 16.dp)
                                }
                                Text(
                                    text = lineCode ?: "All",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = pillText,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                if (onClearSelection != null && selectedStationId != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .smokedDarkGlass(shape = CircleShape, borderWidth = 1.dp)
                            .tactileClickable(role = Role.Button) {
                                onClearSelection()
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = clearActionLabel,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = RailGlassColors.SecondaryText,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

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
                        color = RailGlassColors.SecondaryText,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(
                        items = filtered,
                        key = { it.id },
                        contentType = { "station_sheet_row" },
                    ) { station ->
                        FlatStationSheetRow(
                            station = station,
                            isSelected = station.id == selectedStationId,
                            showLineTag = true,
                            glassPalette = activeGlassPalette,
                            applyOuterPadding = false,
                            onClick = {
                                onSelectStation(station)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BalanceSyncModalSheet(
    card: BeepCardEntity,
    onQuickReload: (Long) -> Unit,
    onSetExactBalance: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    SyncBalanceSheet(
        card = card,
        onSaveBalance = { exactCentavos ->
            val delta = exactCentavos - card.balanceCentavos
            if (delta > 0L && delta in setOf(5_000L, 10_000L, 20_000L, 50_000L)) {
                onQuickReload(delta)
            } else {
                onSetExactBalance(exactCentavos)
            }
        },
        onDismiss = onDismiss,
    )
}

fun filterPesoText(raw: String): String {
    return buildString {
        var dotSeen = false
        var decimals = 0
        for (ch in raw) {
            if (ch.isDigit()) {
                if (dotSeen) {
                    if (decimals < 2) {
                        append(ch)
                        decimals++
                    }
                } else if (length < 6) {
                    append(ch)
                }
            } else if (ch == '.' && !dotSeen) {
                dotSeen = true
                if (isEmpty()) append('0')
                append('.')
            }
        }
    }
}
