package com.trencheck.app.ui.fares

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.StationGeoCoordinate
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlinx.coroutines.launch

// Official rail line palette for the geographic map
private val Lrt1LineColor = Color(0xFF3B82F6) // Cobalt Blue
private val Lrt2LineColor = Color(0xFFF97316) // Amber Orange
private val Mrt3LineColor = Color(0xFFF43F5E) // DOTr Crimson-Rose

// Dark Metro Manila geographic basemap colors
private val MapWaterFillColor = Color(0xFF07111E)
private val MapWaterShorelineColor = Color(0xFF132238)
private val MapDistrictBorderColor = Color(0xFF12151C)
private val MapCityWatermarkColor = Color(0xFF475569)
private val MapWaterLabelColor = Color(0xFF2B4263)
private val MapInterchangeDashColor = Color(0x99FFFFFF)
private val MapCalloutBgColor = Color(0xE00C0E13)
private val MapCalloutBorderColor = Color(0xFF2E2E2E)
private val FlatResetButtonFill = Color(0xFF141414)
private val FlatResetButtonBorder = Color(0xFF2E2E2E)
private val MapLegendShape = RoundedCornerShape(14.dp)

// WGS84 geographic bounding box covering Metro Manila rail corridor (Cavite Ext to FPJ & Antipolo)
private const val MAP_MIN_LAT = 14.475
private const val MAP_MAX_LAT = 14.668
private const val MAP_MIN_LON = 120.972
private const val MAP_MAX_LON = 121.132
private val MAP_COS_REF_LAT = cos(Math.toRadians(14.58))
private val MAP_GEO_WIDTH = (MAP_MAX_LON - MAP_MIN_LON) * MAP_COS_REF_LAT
private const val MAP_GEO_HEIGHT = MAP_MAX_LAT - MAP_MIN_LAT

private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 4.5f
private const val LABEL_REVEAL_ZOOM = 1.55f

private val INTERCHANGE_PAIRS = listOf(
    "LRT1-DJO" to "LRT2-REC",
    "LRT2-CUB" to "MRT3-CUB",
    "LRT1-EDS" to "MRT3-TAF",
)

private val INTERCHANGE_HUB_IDS = setOf(
    "LRT1-DJO",
    "LRT2-REC",
    "LRT2-CUB",
    "MRT3-CUB",
    "LRT1-EDS",
    "MRT3-TAF",
)

private val DEFAULT_VISIBLE_TERMINAL_IDS = setOf(
    "LRT1-FPJ",
    "LRT1-DRS",
    "LRT2-ANT",
    "MRT3-NAV",
)

// Real-world Manila Bay eastern shoreline coordinates (North -> South)
private val MANILA_BAY_COASTLINE = listOf(
    StationGeoCoordinate(14.668, 120.960),
    StationGeoCoordinate(14.648, 120.965),
    StationGeoCoordinate(14.628, 120.967),
    StationGeoCoordinate(14.610, 120.968),
    StationGeoCoordinate(14.596, 120.971),
    StationGeoCoordinate(14.584, 120.976),
    StationGeoCoordinate(14.569, 120.980),
    StationGeoCoordinate(14.556, 120.982),
    StationGeoCoordinate(14.544, 120.981),
    StationGeoCoordinate(14.534, 120.978),
    StationGeoCoordinate(14.520, 120.978),
    StationGeoCoordinate(14.504, 120.980),
    StationGeoCoordinate(14.489, 120.979),
    StationGeoCoordinate(14.475, 120.976),
)

// Real-world Pasig River path (Manila Bay mouth -> Quiapo -> Sta. Ana -> Guadalupe -> Pasig -> Laguna)
private val PASIG_RIVER_COORDS = listOf(
    StationGeoCoordinate(14.595, 120.968),
    StationGeoCoordinate(14.596, 120.978),
    StationGeoCoordinate(14.595, 120.986),
    StationGeoCoordinate(14.592, 120.996),
    StationGeoCoordinate(14.586, 121.007),
    StationGeoCoordinate(14.588, 121.017),
    StationGeoCoordinate(14.576, 121.025),
    StationGeoCoordinate(14.568, 121.036),
    StationGeoCoordinate(14.568, 121.046),
    StationGeoCoordinate(14.563, 121.058),
    StationGeoCoordinate(14.557, 121.073),
    StationGeoCoordinate(14.542, 121.084),
    StationGeoCoordinate(14.516, 121.096),
    StationGeoCoordinate(14.486, 121.112),
)

// Real-world Marikina River path (Pasig confluence -> Ortigas/Eastwood -> Santolan -> Marikina north)
private val MARIKINA_RIVER_COORDS = listOf(
    StationGeoCoordinate(14.557, 121.073),
    StationGeoCoordinate(14.576, 121.078),
    StationGeoCoordinate(14.597, 121.082),
    StationGeoCoordinate(14.614, 121.083),
    StationGeoCoordinate(14.624, 121.084),
    StationGeoCoordinate(14.642, 121.093),
    StationGeoCoordinate(14.668, 121.102),
)

// San Juan River tributary (Sta. Mesa confluence -> V. Mapa -> Quezon City)
private val SAN_JUAN_RIVER_COORDS = listOf(
    StationGeoCoordinate(14.588, 121.017),
    StationGeoCoordinate(14.602, 121.021),
    StationGeoCoordinate(14.616, 121.022),
    StationGeoCoordinate(14.632, 121.024),
)

// Subtle Metro Manila city/district boundary line hints
private val DISTRICT_BOUNDARY_LINES: List<List<StationGeoCoordinate>> = listOf(
    // Quezon City / Manila / Caloocan north-west separator
    listOf(
        StationGeoCoordinate(14.668, 121.004),
        StationGeoCoordinate(14.640, 121.005),
        StationGeoCoordinate(14.618, 121.014),
        StationGeoCoordinate(14.600, 121.024),
    ),
    // Mandaluyong / San Juan / Quezon City east-west separator
    listOf(
        StationGeoCoordinate(14.603, 121.024),
        StationGeoCoordinate(14.598, 121.052),
        StationGeoCoordinate(14.594, 121.081),
    ),
    // Makati / Pasay / Taguig southern boundary
    listOf(
        StationGeoCoordinate(14.560, 120.992),
        StationGeoCoordinate(14.549, 121.014),
        StationGeoCoordinate(14.534, 121.032),
        StationGeoCoordinate(14.525, 121.064),
    ),
    // Pasay / Parañaque corridor boundary
    listOf(
        StationGeoCoordinate(14.527, 120.980),
        StationGeoCoordinate(14.524, 121.012),
        StationGeoCoordinate(14.510, 121.045),
    ),
    // Marikina / Pasig / Cainta eastern separator
    listOf(
        StationGeoCoordinate(14.668, 121.086),
        StationGeoCoordinate(14.622, 121.084),
        StationGeoCoordinate(14.590, 121.106),
    ),
)

@Immutable
private data class CityWatermark(
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

private val CITY_WATERMARKS = listOf(
    CityWatermark("Quezon City", 14.648, 121.064),
    CityWatermark("Manila", 14.616, 121.001),
    CityWatermark("San Juan", 14.602, 121.034),
    CityWatermark("Mandaluyong", 14.579, 121.030),
    CityWatermark("Makati", 14.557, 121.018),
    CityWatermark("Pasig", 14.577, 121.088),
    CityWatermark("Marikina", 14.644, 121.106),
    CityWatermark("Pasay", 14.539, 121.014),
    CityWatermark("Parañaque", 14.496, 121.016),
)

private enum class CalloutAnchor {
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
    TOP_RIGHT,
    BOTTOM_RIGHT,
}

@Immutable
private data class ActiveRouteSegments(
    val hasCompleteRoute: Boolean,
    val activeStationIds: Set<String>,
    val activeEdges: Set<Pair<String, String>>,
    val activeTransferPair: Pair<String, String>?,
)

private fun lineColorFor(lineCode: String): Color = when (lineCode) {
    "LRT-1" -> Lrt1LineColor
    "LRT-2" -> Lrt2LineColor
    "MRT-3" -> Mrt3LineColor
    else -> TrenCheckColors.PureWhite
}

private fun displayStationTagName(station: StationEntity): String = when (station.id) {
    "LRT1-FPJ" -> "Fernando Poe Jr."
    "LRT1-RED" -> "Redemptorist–Aseana"
    "LRT1-NIN" -> "Ninoy Aquino Ave"
    "LRT2-CUB", "MRT3-CUB" -> "Araneta Center–Cubao"
    "LRT2-MAR" -> "Marikina–Pasig"
    "MRT3-GMA" -> "GMA–Kamuning"
    "MRT3-SAN" -> "Santolan–Annapolis"
    else -> station.name
}

private fun calloutAnchorFor(station: StationEntity): CalloutAnchor = when (station.id) {
    // LRT-1 top east-west bend
    "LRT1-FPJ" -> CalloutAnchor.TOP
    "LRT1-BAL" -> CalloutAnchor.BOTTOM
    // LRT-1 interchanges staggered cleanly away from partner stations
    "LRT1-DJO" -> CalloutAnchor.LEFT
    "LRT2-REC" -> CalloutAnchor.BOTTOM_RIGHT
    "LRT1-EDS" -> CalloutAnchor.LEFT
    "MRT3-TAF" -> CalloutAnchor.BOTTOM_RIGHT
    // Cubao interchange pair staggered north-east vs south-east
    "LRT2-CUB" -> CalloutAnchor.TOP_RIGHT
    "MRT3-CUB" -> CalloutAnchor.BOTTOM_RIGHT
    // Cavite Ext stations placed east (over land, away from Manila Bay)
    "LRT1-RED", "LRT1-MIA", "LRT1-PIT", "LRT1-NIN", "LRT1-DRS" -> CalloutAnchor.RIGHT
    else -> when (station.lineCode) {
        "LRT-1" -> if (station.sequence % 2 == 0) CalloutAnchor.RIGHT else CalloutAnchor.LEFT
        "LRT-2" -> when (station.id) {
            "LRT2-ANT" -> CalloutAnchor.TOP
            else -> if (station.sequence % 2 == 0) CalloutAnchor.BOTTOM else CalloutAnchor.TOP
        }
        "MRT-3" -> when (station.id) {
            "MRT3-NAV", "MRT3-QAV", "MRT3-ORT", "MRT3-AYA", "MRT3-MAG" -> CalloutAnchor.RIGHT
            else -> if (station.sequence % 2 == 0) CalloutAnchor.LEFT else CalloutAnchor.RIGHT
        }
        else -> CalloutAnchor.RIGHT
    }
}

private fun computeActiveRouteSegments(
    resolvedFare: ResolvedTripFare?,
    stationsByLine: Map<String, List<StationEntity>>,
): ActiveRouteSegments {
    if (resolvedFare == null || resolvedFare.origin.id == resolvedFare.destination.id) {
        return ActiveRouteSegments(
            hasCompleteRoute = false,
            activeStationIds = emptySet(),
            activeEdges = emptySet(),
            activeTransferPair = null,
        )
    }

    val stationIds = mutableSetOf<String>()
    val edges = mutableSetOf<Pair<String, String>>()

    fun addLineLeg(start: StationEntity, end: StationEntity) {
        val ordered = stationsByLine[start.lineCode].orEmpty()
        val sIdx = ordered.indexOfFirst { it.id == start.id }
        val eIdx = ordered.indexOfFirst { it.id == end.id }
        if (sIdx == -1 || eIdx == -1) {
            stationIds += start.id
            stationIds += end.id
            return
        }
        val slice = if (sIdx <= eIdx) {
            ordered.subList(sIdx, eIdx + 1)
        } else {
            ordered.subList(eIdx, sIdx + 1).reversed()
        }
        slice.forEach { stationIds += it.id }
        for (i in 0 until slice.lastIndex) {
            val a = slice[i].id
            val b = slice[i + 1].id
            edges += (a to b)
            edges += (b to a)
        }
    }

    val transfer = resolvedFare.transferBreakdown
    val transferPair = if (transfer == null) {
        addLineLeg(resolvedFare.origin, resolvedFare.destination)
        null
    } else {
        addLineLeg(transfer.leg1Origin, transfer.leg1TransferExit)
        addLineLeg(transfer.leg2TransferEntry, transfer.leg2Destination)
        transfer.leg1TransferExit.id to transfer.leg2TransferEntry.id
    }

    return ActiveRouteSegments(
        hasCompleteRoute = true,
        activeStationIds = stationIds,
        activeEdges = edges,
        activeTransferPair = transferPair,
    )
}

private data class GeoProjection(
    val viewportWidth: Float,
    val viewportHeight: Float,
    val fitScale: Float,
    val originX: Float,
    val originY: Float,
    val zoom: Float,
    val pan: Offset,
) {
    private val center = Offset(viewportWidth / 2f, viewportHeight / 2f)

    fun projectBase(lat: Double, lon: Double): Offset {
        val x = originX + ((lon - MAP_MIN_LON) * MAP_COS_REF_LAT).toFloat() * fitScale
        val y = originY + (MAP_MAX_LAT - lat).toFloat() * fitScale
        return Offset(x, y)
    }

    fun projectScreen(lat: Double, lon: Double): Offset {
        val base = projectBase(lat, lon)
        return center + (base - center) * zoom + pan
    }
}

private fun buildGeoProjection(
    viewportSize: IntSize,
    zoom: Float,
    pan: Offset,
    padHorizontalPx: Float,
    padTopPx: Float,
    padBottomPx: Float,
): GeoProjection? {
    if (viewportSize.width <= 0 || viewportSize.height <= 0) return null
    val w = viewportSize.width.toFloat()
    val h = viewportSize.height.toFloat()
    val availW = (w - padHorizontalPx * 2f).coerceAtLeast(1f)
    val availH = (h - padTopPx - padBottomPx).coerceAtLeast(1f)
    val fitScale = min(availW / MAP_GEO_WIDTH.toFloat(), availH / MAP_GEO_HEIGHT.toFloat())
    val mapDrawW = MAP_GEO_WIDTH.toFloat() * fitScale
    val mapDrawH = MAP_GEO_HEIGHT.toFloat() * fitScale
    val originX = padHorizontalPx + (availW - mapDrawW) / 2f
    val originY = padTopPx + (availH - mapDrawH) / 2f
    return GeoProjection(
        viewportWidth = w,
        viewportHeight = h,
        fitScale = fitScale,
        originX = originX,
        originY = originY,
        zoom = zoom,
        pan = pan,
    )
}

private fun clampPanOffset(
    pan: Offset,
    zoom: Float,
    viewportSize: IntSize,
): Offset {
    if (viewportSize.width <= 0 || viewportSize.height <= 0) return Offset.Zero
    val maxPanX = (viewportSize.width * (zoom - 1f) * 0.55f) + viewportSize.width * 0.12f
    val maxPanY = (viewportSize.height * (zoom - 1f) * 0.55f) + viewportSize.height * 0.12f
    return Offset(
        x = pan.x.coerceIn(-maxPanX, maxPanX),
        y = pan.y.coerceIn(-maxPanY, maxPanY),
    )
}

/**
 * 100% offline dark Metro Manila geographic rail map rendered natively with Compose Canvas:
 * - True aspect-ratio WGS84 projection of all 51 stations across LRT-1, LRT-2, and MRT-3.
 * - Dark vector basemap with Manila Bay coastline, Pasig & Marikina rivers, and city watermarks.
 * - Multi-touch pinch-to-zoom (1.0x–4.5x), drag-to-pan, double-tap zoom/reset, and 48.dp station hit targets.
 * - Zoom-aware progressive label disclosure and active route segment highlighting.
 */
@Composable
fun InteractiveRailGeoMap(
    allStations: List<StationEntity>,
    originStationId: String?,
    destinationStationId: String?,
    resolvedRoute: ResolvedTripFare?,
    onTapStation: (StationEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val coroutineScope = rememberCoroutineScope()

    val stationsByLine = remember(allStations) {
        allStations
            .groupBy { it.lineCode }
            .mapValues { (_, list) -> list.sortedBy { it.sequence } }
    }
    val stationsById = remember(allStations) {
        allStations.associateBy { it.id }
    }
    val routeSegments = remember(resolvedRoute, stationsByLine) {
        computeActiveRouteSegments(resolvedRoute, stationsByLine)
    }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val zoomAnim = remember { Animatable(MIN_ZOOM) }
    val panAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

    val currentStations by rememberUpdatedState(allStations)
    val currentOnTapStation by rememberUpdatedState(onTapStation)

    val padHorizontalPx = with(density) { 18.dp.toPx() }
    val padTopPx = with(density) { 26.dp.toPx() }
    val padBottomPx = with(density) { 188.dp.toPx() }
    val tapHitRadiusPx = with(density) { 26.dp.toPx() } // 52.dp diameter comfortable touch target

    val zoom = zoomAnim.value
    val pan = panAnim.value
    val allLabelsAlpha by animateFloatAsState(
        targetValue = if (zoom >= LABEL_REVEAL_ZOOM) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "map_all_labels_alpha",
    )

    val cityLabelStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.6.sp,
            color = MapCityWatermarkColor,
        )
    }
    val waterLabelStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = MapWaterLabelColor,
        )
    }
    val calloutTextStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = TrenCheckColors.PureWhite,
        )
    }
    val selectedCalloutTextStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            color = TrenCheckColors.PureWhite,
        )
    }
    val badgeTextStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            lineHeight = 10.sp,
            letterSpacing = 0.5.sp,
            color = TrenCheckColors.PureBlack,
        )
    }

    val measuredCityLabels = remember(textMeasurer, cityLabelStyle) {
        CITY_WATERMARKS.map { city ->
            city to textMeasurer.measure(city.name.uppercase(), style = cityLabelStyle)
        }
    }
    val measuredManilaBayLabel = remember(textMeasurer, waterLabelStyle) {
        textMeasurer.measure("MANILA BAY", style = waterLabelStyle)
    }
    val measuredOriginBadge = remember(textMeasurer, badgeTextStyle) {
        textMeasurer.measure("ORIGIN", style = badgeTextStyle)
    }
    val measuredExitBadge = remember(textMeasurer, badgeTextStyle) {
        textMeasurer.measure("EXIT", style = badgeTextStyle)
    }

    // Track last drawn callout rectangles for direct label-tap hit testing
    val lastCalloutHits = remember { mutableListOf<Pair<StationEntity, Rect>>() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .clipToBounds()
            .onSizeChanged { viewportSize = it },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, gesturePan, gestureZoom, _ ->
                        val size = viewportSize
                        if (size.width <= 0 || size.height <= 0) return@detectTransformGestures
                        val oldZoom = zoomAnim.value
                        val newZoom = (oldZoom * gestureZoom).coerceIn(MIN_ZOOM, MAX_ZOOM)
                        val zoomRatio = newZoom / oldZoom
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val rawPan = (panAnim.value + center - centroid) * zoomRatio +
                            centroid - center + gesturePan
                        val clampedPan = clampPanOffset(rawPan, newZoom, size)
                        coroutineScope.launch {
                            zoomAnim.snapTo(newZoom)
                            panAnim.snapTo(clampedPan)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            val proj = buildGeoProjection(
                                viewportSize = viewportSize,
                                zoom = zoomAnim.value,
                                pan = panAnim.value,
                                padHorizontalPx = padHorizontalPx,
                                padTopPx = padTopPx,
                                padBottomPx = padBottomPx,
                            ) ?: return@detectTapGestures

                            // 1. Prefer closest station pin within 48.dp+ hit radius
                            var nearestStation: StationEntity? = null
                            var nearestDist = tapHitRadiusPx
                            currentStations.forEach { station ->
                                val screenPos = proj.projectScreen(station.latitude, station.longitude)
                                val dist = hypot(
                                    (tapOffset.x - screenPos.x).toDouble(),
                                    (tapOffset.y - screenPos.y).toDouble(),
                                ).toFloat()
                                if (dist < nearestDist) {
                                    nearestDist = dist
                                    nearestStation = station
                                }
                            }

                            // 2. Fallback: allow tapping directly on any visible station callout pill
                            if (nearestStation == null) {
                                val paddedTapHit = lastCalloutHits.firstOrNull { (_, rect) ->
                                    rect.inflate(6f).contains(tapOffset)
                                }
                                nearestStation = paddedTapHit?.first
                            }

                            nearestStation?.let { hit ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentOnTapStation(hit)
                            }
                        },
                        onDoubleTap = { tapOffset ->
                            val size = viewportSize
                            if (size.width <= 0 || size.height <= 0) return@detectTapGestures
                            coroutineScope.launch {
                                val currentZoom = zoomAnim.value
                                if (currentZoom < 1.85f) {
                                    val targetZoom = 2.5f
                                    val ratio = targetZoom / currentZoom
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val targetPan = clampPanOffset(
                                        pan = (panAnim.value + center - tapOffset) * ratio + tapOffset - center,
                                        zoom = targetZoom,
                                        viewportSize = size,
                                    )
                                    launch { zoomAnim.animateTo(targetZoom, TrenCheckMotion.ProgressSlideSpring) }
                                    launch { panAnim.animateTo(targetPan, tween(240)) }
                                } else {
                                    launch { zoomAnim.animateTo(MIN_ZOOM, TrenCheckMotion.ProgressSlideSpring) }
                                    launch { panAnim.animateTo(Offset.Zero, tween(240)) }
                                }
                            }
                        },
                    )
                },
        ) {
            val proj = buildGeoProjection(
                viewportSize = IntSize(size.width.toInt(), size.height.toInt()),
                zoom = zoom,
                pan = pan,
                padHorizontalPx = padHorizontalPx,
                padTopPx = padTopPx,
                padBottomPx = padBottomPx,
            ) ?: return@Canvas

            // 1. Dark Geographic Vector Basemap (Manila Bay, District Strokes, Rivers, City Labels)
            drawGeographicBasemap(
                proj = proj,
                measuredCityLabels = measuredCityLabels,
                measuredManilaBayLabel = measuredManilaBayLabel,
            )

            // 2. Color-Coded Rail Polylines & Dashed Interchange Walkways (with active route highlighting)
            drawRailNetworkPolylines(
                proj = proj,
                stationsByLine = stationsByLine,
                stationsById = stationsById,
                routeSegments = routeSegments,
            )

            // 3. Station Pins (Standard, Interchange Double-Ring, Origin Halo, Exit Marker)
            drawStationPins(
                proj = proj,
                stations = allStations,
                originStationId = originStationId,
                destinationStationId = destinationStationId,
                routeSegments = routeSegments,
            )

            // 4. Zoom-Aware Non-Overlapping Station Callout Tags & ORIGIN / EXIT Pill Badges
            lastCalloutHits.clear()
            drawStationCalloutsAndBadges(
                proj = proj,
                stations = allStations,
                originStationId = originStationId,
                destinationStationId = destinationStationId,
                routeSegments = routeSegments,
                allLabelsAlpha = allLabelsAlpha,
                textMeasurer = textMeasurer,
                calloutTextStyle = calloutTextStyle,
                selectedCalloutTextStyle = selectedCalloutTextStyle,
                measuredOriginBadge = measuredOriginBadge,
                measuredExitBadge = measuredExitBadge,
                recordedCallouts = lastCalloutHits,
            )
        }

        // Top-Left Glassmorphic Map Legend (Container Surface -> smokedDarkGlass)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 12.dp)
                .smokedDarkGlass(shape = MapLegendShape)
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            MapLegendLineRow(lineCode = "LRT-1", color = Lrt1LineColor)
            MapLegendLineRow(lineCode = "LRT-2", color = Lrt2LineColor)
            MapLegendLineRow(lineCode = "MRT-3", color = Mrt3LineColor)
        }

        // Top-Right Flat Circular Reset-Camera Button (38.dp visual inside 48.dp touch target)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp, top = 8.dp)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .tactileClickable(role = Role.Button) {
                    coroutineScope.launch {
                        launch { zoomAnim.animateTo(MIN_ZOOM, TrenCheckMotion.ProgressSlideSpring) }
                        launch { panAnim.animateTo(Offset.Zero, tween(240)) }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(FlatResetButtonFill)
                    .border(1.dp, FlatResetButtonBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "Reset map view",
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MapLegendLineRow(
    lineCode: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        TrainLineIcon(lineCode = lineCode, size = 14.dp)
        Box(
            modifier = Modifier
                .width(12.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = lineCode,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = TrenCheckColors.PureWhite,
            maxLines = 1,
            softWrap = false,
        )
    }
}

private fun DrawScope.drawGeographicBasemap(
    proj: GeoProjection,
    measuredCityLabels: List<Pair<CityWatermark, androidx.compose.ui.text.TextLayoutResult>>,
    measuredManilaBayLabel: androidx.compose.ui.text.TextLayoutResult,
) {
    val shorelineStroke = 1.dp.toPx()

    // 1. Manila Bay western coastline water polygon
    val bayCoastPoints = MANILA_BAY_COASTLINE.map { proj.projectScreen(it.latitude, it.longitude) }
    if (bayCoastPoints.size >= 2) {
        val bayFillPath = Path().apply {
            val topY = minOf(-size.height, bayCoastPoints.first().y - 200f)
            val bottomY = maxOf(size.height * 2f, bayCoastPoints.last().y + 200f)
            val leftX = minOf(-size.width, bayCoastPoints.minOf { it.x } - 300f)
            moveTo(leftX, topY)
            lineTo(bayCoastPoints.first().x, topY)
            bayCoastPoints.forEach { pt -> lineTo(pt.x, pt.y) }
            lineTo(bayCoastPoints.last().x, bottomY)
            lineTo(leftX, bottomY)
            close()
        }
        drawPath(path = bayFillPath, color = MapWaterFillColor)

        val coastPath = Path().apply {
            moveTo(bayCoastPoints.first().x, bayCoastPoints.first().y)
            for (i in 1 until bayCoastPoints.size) {
                lineTo(bayCoastPoints[i].x, bayCoastPoints[i].y)
            }
        }
        drawPath(
            path = coastPath,
            color = MapWaterShorelineColor,
            style = Stroke(width = shorelineStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    // 2. Subtle Metro Manila district boundary lines (#12151C)
    val districtStroke = 1.dp.toPx()
    DISTRICT_BOUNDARY_LINES.forEach { coords ->
        val pts = coords.map { proj.projectScreen(it.latitude, it.longitude) }
        if (pts.size >= 2) {
            val path = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].x, pts[i].y)
                }
            }
            drawPath(
                path = path,
                color = MapDistrictBorderColor,
                style = Stroke(width = districtStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }

    // 3. Pasig River, Marikina River & San Juan River waterways
    fun drawRiver(coords: List<StationGeoCoordinate>, baseWidthDp: Float) {
        val pts = coords.map { proj.projectScreen(it.latitude, it.longitude) }
        if (pts.size < 2) return
        val path = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 1 until pts.size) {
                lineTo(pts[i].x, pts[i].y)
            }
        }
        val riverWidth = (baseWidthDp.dp.toPx() * (0.85f + proj.zoom * 0.28f)).coerceAtMost(18.dp.toPx())
        // Subtle shoreline casing
        drawPath(
            path = path,
            color = MapWaterShorelineColor,
            style = Stroke(
                width = riverWidth + 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
        // Deep slate-navy river interior
        drawPath(
            path = path,
            color = MapWaterFillColor,
            style = Stroke(
                width = riverWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }

    drawRiver(SAN_JUAN_RIVER_COORDS, baseWidthDp = 3.2f)
    drawRiver(MARIKINA_RIVER_COORDS, baseWidthDp = 4.5f)
    drawRiver(PASIG_RIVER_COORDS, baseWidthDp = 6.5f)

    // 4. Manila Bay & Metro Manila City Watermark Labels
    val bayAnchor = proj.projectScreen(14.552, 120.973)
    val bayTopLeft = Offset(
        x = (bayAnchor.x - measuredManilaBayLabel.size.width * 0.65f).coerceAtLeast(8.dp.toPx()),
        y = bayAnchor.y - measuredManilaBayLabel.size.height / 2f,
    )
    if (bayTopLeft.x < size.width && bayTopLeft.y > -20f && bayTopLeft.y < size.height) {
        drawText(textLayoutResult = measuredManilaBayLabel, topLeft = bayTopLeft)
    }

    measuredCityLabels.forEach { (city, layout) ->
        val pt = proj.projectScreen(city.latitude, city.longitude)
        val topLeft = Offset(
            x = pt.x - layout.size.width / 2f,
            y = pt.y - layout.size.height / 2f,
        )
        if (topLeft.x + layout.size.width > 0f &&
            topLeft.x < size.width &&
            topLeft.y + layout.size.height > 0f &&
            topLeft.y < size.height
        ) {
            drawText(textLayoutResult = layout, topLeft = topLeft)
        }
    }
}

private fun DrawScope.drawRailNetworkPolylines(
    proj: GeoProjection,
    stationsByLine: Map<String, List<StationEntity>>,
    stationsById: Map<String, StationEntity>,
    routeSegments: ActiveRouteSegments,
) {
    val baseWidth = 4.dp.toPx()
    val activeCoreWidth = 5.dp.toPx()
    val activeGlowWidth = 12.dp.toPx()
    val inactiveAlpha = if (routeSegments.hasCompleteRoute) 0.28f else 0.95f
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

    // 1. Base (dimmed when a complete route is active) rail polylines
    listOf("LRT-1", "LRT-2", "MRT-3").forEach { lineCode ->
        val lineStations = stationsByLine[lineCode].orEmpty()
        if (lineStations.size < 2) return@forEach
        val color = lineColorFor(lineCode).copy(alpha = inactiveAlpha)
        val path = Path().apply {
            val firstPt = proj.projectScreen(lineStations.first().latitude, lineStations.first().longitude)
            moveTo(firstPt.x, firstPt.y)
            for (i in 1 until lineStations.size) {
                val pt = proj.projectScreen(lineStations[i].latitude, lineStations[i].longitude)
                lineTo(pt.x, pt.y)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = baseWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }

    // 2. Dashed white interchange walkways
    INTERCHANGE_PAIRS.forEach { (idA, idB) ->
        val a = stationsById[idA] ?: return@forEach
        val b = stationsById[idB] ?: return@forEach
        val pA = proj.projectScreen(a.latitude, a.longitude)
        val pB = proj.projectScreen(b.latitude, b.longitude)
        val isActiveTransfer = routeSegments.activeTransferPair?.let { (tA, tB) ->
            (tA == idA && tB == idB) || (tA == idB && tB == idA)
        } == true

        if (isActiveTransfer) {
            drawLine(
                color = Color(0x40FFFFFF),
                start = pA,
                end = pB,
                strokeWidth = 8.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = TrenCheckColors.PureWhite,
                start = pA,
                end = pB,
                strokeWidth = 2.75.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = dashEffect,
            )
        } else {
            drawLine(
                color = if (routeSegments.hasCompleteRoute) {
                    MapInterchangeDashColor.copy(alpha = 0.25f)
                } else {
                    MapInterchangeDashColor
                },
                start = pA,
                end = pB,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = dashEffect,
            )
        }
    }

    // 3. Highlighted active route segment(s) with soft glow
    if (routeSegments.hasCompleteRoute) {
        listOf("LRT-1", "LRT-2", "MRT-3").forEach { lineCode ->
            val lineStations = stationsByLine[lineCode].orEmpty()
            val lineColor = lineColorFor(lineCode)
            for (i in 0 until lineStations.lastIndex) {
                val sA = lineStations[i]
                val sB = lineStations[i + 1]
                if ((sA.id to sB.id) in routeSegments.activeEdges) {
                    val pA = proj.projectScreen(sA.latitude, sA.longitude)
                    val pB = proj.projectScreen(sB.latitude, sB.longitude)
                    drawLine(
                        color = lineColor.copy(alpha = 0.28f),
                        start = pA,
                        end = pB,
                        strokeWidth = activeGlowWidth,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = lineColor,
                        start = pA,
                        end = pB,
                        strokeWidth = activeCoreWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStationPins(
    proj: GeoProjection,
    stations: List<StationEntity>,
    originStationId: String?,
    destinationStationId: String?,
    routeSegments: ActiveRouteSegments,
) {
    val standardRadius = 4.75.dp.toPx()
    val hubOuterRadius = 6.dp.toPx()
    val ringStroke = 2.dp.toPx()

    // Draw non-selected stations first so selected Origin/Destination pins always sit cleanly on top
    val orderedStations = stations.sortedBy { s ->
        when (s.id) {
            originStationId -> 3
            destinationStationId -> 2
            in INTERCHANGE_HUB_IDS -> 1
            else -> 0
        }
    }

    orderedStations.forEach { station ->
        val center = proj.projectScreen(station.latitude, station.longitude)
        if (center.x < -30f || center.x > size.width + 30f || center.y < -30f || center.y > size.height + 30f) {
            return@forEach
        }

        val isOrigin = station.id == originStationId
        val isDest = station.id == destinationStationId
        val isHub = station.id in INTERCHANGE_HUB_IDS
        val isDimmed = routeSegments.hasCompleteRoute &&
            !isOrigin && !isDest &&
            station.id !in routeSegments.activeStationIds
        val alpha = if (isDimmed) 0.28f else 1.0f
        val lineColor = lineColorFor(station.lineCode).copy(alpha = alpha)

        when {
            isOrigin -> {
                // Glowing #FFFFFF radial halo + solid #FFFFFF core
                val haloRadius = 18.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66FFFFFF), Color.Transparent),
                        center = center,
                        radius = haloRadius,
                    ),
                    radius = haloRadius,
                    center = center,
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 7.5.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = lineColorFor(station.lineCode),
                    radius = 7.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = 2.5.dp.toPx(),
                    center = center,
                )
            }

            isDest -> {
                val haloRadius = 17.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x59FFFFFF), Color.Transparent),
                        center = center,
                        radius = haloRadius,
                    ),
                    radius = haloRadius,
                    center = center,
                )
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = 7.5.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = 7.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.25.dp.toPx()),
                )
                drawCircle(
                    color = lineColorFor(station.lineCode),
                    radius = 3.2.dp.toPx(),
                    center = center,
                )
            }

            isHub -> {
                // Concentric double-ring interchange hub marker
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = hubOuterRadius,
                    center = center,
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite.copy(alpha = alpha),
                    radius = hubOuterRadius,
                    center = center,
                    style = Stroke(width = 1.75.dp.toPx()),
                )
                drawCircle(
                    color = lineColor,
                    radius = 2.6.dp.toPx(),
                    center = center,
                )
            }

            else -> {
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = standardRadius,
                    center = center,
                )
                drawCircle(
                    color = lineColor,
                    radius = standardRadius,
                    center = center,
                    style = Stroke(width = ringStroke),
                )
            }
        }
    }
}

private fun DrawScope.drawStationCalloutsAndBadges(
    proj: GeoProjection,
    stations: List<StationEntity>,
    originStationId: String?,
    destinationStationId: String?,
    routeSegments: ActiveRouteSegments,
    allLabelsAlpha: Float,
    textMeasurer: TextMeasurer,
    calloutTextStyle: TextStyle,
    selectedCalloutTextStyle: TextStyle,
    measuredOriginBadge: androidx.compose.ui.text.TextLayoutResult,
    measuredExitBadge: androidx.compose.ui.text.TextLayoutResult,
    recordedCallouts: MutableList<Pair<StationEntity, Rect>>,
) {
    val occupiedRects = mutableListOf<Rect>()
    val padH = 5.dp.toPx()
    val padV = 2.5.dp.toPx()
    val pinGap = 9.dp.toPx()
    val cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    val badgePadH = 6.dp.toPx()
    val badgePadV = 2.dp.toPx()

    // Priority order: Origin -> Destination -> Terminals -> Interchange Hubs -> Active Route -> Other stations
    val prioritizedStations = stations.sortedBy { s ->
        when {
            s.id == originStationId -> 0
            s.id == destinationStationId -> 1
            s.id in DEFAULT_VISIBLE_TERMINAL_IDS -> 2
            s.id in INTERCHANGE_HUB_IDS -> 3
            s.id in routeSegments.activeStationIds -> 4
            else -> 5
        }
    }

    // Helper to compute pill rect for a given station & anchor
    fun computeCalloutRect(
        pinCenter: Offset,
        pillWidth: Float,
        pillHeight: Float,
        anchor: CalloutAnchor,
    ): Rect {
        return when (anchor) {
            CalloutAnchor.LEFT -> Rect(
                left = pinCenter.x - pinGap - pillWidth,
                top = pinCenter.y - pillHeight / 2f,
                right = pinCenter.x - pinGap,
                bottom = pinCenter.y + pillHeight / 2f,
            )
            CalloutAnchor.RIGHT -> Rect(
                left = pinCenter.x + pinGap,
                top = pinCenter.y - pillHeight / 2f,
                right = pinCenter.x + pinGap + pillWidth,
                bottom = pinCenter.y + pillHeight / 2f,
            )
            CalloutAnchor.TOP -> Rect(
                left = pinCenter.x - pillWidth / 2f,
                top = pinCenter.y - pinGap - pillHeight,
                right = pinCenter.x + pillWidth / 2f,
                bottom = pinCenter.y - pinGap,
            )
            CalloutAnchor.BOTTOM -> Rect(
                left = pinCenter.x - pillWidth / 2f,
                top = pinCenter.y + pinGap,
                right = pinCenter.x + pillWidth / 2f,
                bottom = pinCenter.y + pinGap + pillHeight,
            )
            CalloutAnchor.TOP_RIGHT -> Rect(
                left = pinCenter.x + pinGap * 0.85f,
                top = pinCenter.y - pinGap * 0.65f - pillHeight,
                right = pinCenter.x + pinGap * 0.85f + pillWidth,
                bottom = pinCenter.y - pinGap * 0.65f,
            )
            CalloutAnchor.BOTTOM_RIGHT -> Rect(
                left = pinCenter.x + pinGap * 0.85f,
                top = pinCenter.y + pinGap * 0.65f,
                right = pinCenter.x + pinGap * 0.85f + pillWidth,
                bottom = pinCenter.y + pinGap * 0.65f + pillHeight,
            )
        }
    }

    // Reserve ORIGIN & EXIT pill badges directly above selected pins first
    fun drawSelectedPinBadge(
        stationId: String?,
        badgeLayout: androidx.compose.ui.text.TextLayoutResult,
    ) {
        val station = stations.firstOrNull { it.id == stationId } ?: return
        val pinCenter = proj.projectScreen(station.latitude, station.longitude)
        val badgeW = badgeLayout.size.width + badgePadH * 2f
        val badgeH = badgeLayout.size.height + badgePadV * 2f
        val left = (pinCenter.x - badgeW / 2f).coerceIn(4f, (size.width - badgeW - 4f).coerceAtLeast(4f))
        val top = pinCenter.y - 12.dp.toPx() - badgeH
        val badgeRect = Rect(left, top, left + badgeW, top + badgeH)
        occupiedRects += badgeRect.inflate(2f)

        drawRoundRect(
            color = TrenCheckColors.PureWhite,
            topLeft = badgeRect.topLeft,
            size = Size(badgeRect.width, badgeRect.height),
            cornerRadius = CornerRadius(badgeH / 2f, badgeH / 2f),
        )
        drawText(
            textLayoutResult = badgeLayout,
            topLeft = Offset(badgeRect.left + badgePadH, badgeRect.top + badgePadV),
        )
    }

    drawSelectedPinBadge(originStationId, measuredOriginBadge)
    drawSelectedPinBadge(destinationStationId, measuredExitBadge)

    // Draw station name callout pills with progressive zoom disclosure & zero-overlap guard
    prioritizedStations.forEach { station ->
        val isOrigin = station.id == originStationId
        val isDest = station.id == destinationStationId
        val isAlwaysEligible = isOrigin ||
            isDest ||
            station.id in DEFAULT_VISIBLE_TERMINAL_IDS ||
            station.id in INTERCHANGE_HUB_IDS

        if (!isAlwaysEligible && allLabelsAlpha <= 0.02f) return@forEach

        // Avoid duplicate "Araneta Center–Cubao" label at default zoom when neither Cubao station is selected
        if (station.id == "MRT3-CUB" &&
            !isOrigin && !isDest &&
            allLabelsAlpha < 0.5f &&
            originStationId != "MRT3-CUB" &&
            destinationStationId != "MRT3-CUB"
        ) {
            return@forEach
        }

        val pinCenter = proj.projectScreen(station.latitude, station.longitude)
        if (pinCenter.x < -60f || pinCenter.x > size.width + 60f ||
            pinCenter.y < -40f || pinCenter.y > size.height + 40f
        ) {
            return@forEach
        }

        val labelText = displayStationTagName(station)
        val style = if (isOrigin || isDest) selectedCalloutTextStyle else calloutTextStyle
        val measured = textMeasurer.measure(labelText, style = style)
        val pillW = measured.size.width + padH * 2f
        val pillH = measured.size.height + padV * 2f

        val preferredAnchor = calloutAnchorFor(station)
        val fallbackAnchors = when (preferredAnchor) {
            CalloutAnchor.LEFT -> listOf(CalloutAnchor.LEFT, CalloutAnchor.RIGHT, CalloutAnchor.BOTTOM, CalloutAnchor.TOP)
            CalloutAnchor.RIGHT -> listOf(CalloutAnchor.RIGHT, CalloutAnchor.LEFT, CalloutAnchor.BOTTOM, CalloutAnchor.TOP)
            CalloutAnchor.TOP -> listOf(CalloutAnchor.TOP, CalloutAnchor.BOTTOM, CalloutAnchor.RIGHT, CalloutAnchor.LEFT)
            CalloutAnchor.BOTTOM -> listOf(CalloutAnchor.BOTTOM, CalloutAnchor.TOP, CalloutAnchor.RIGHT, CalloutAnchor.LEFT)
            CalloutAnchor.TOP_RIGHT -> listOf(CalloutAnchor.TOP_RIGHT, CalloutAnchor.RIGHT, CalloutAnchor.TOP, CalloutAnchor.LEFT)
            CalloutAnchor.BOTTOM_RIGHT -> listOf(CalloutAnchor.BOTTOM_RIGHT, CalloutAnchor.RIGHT, CalloutAnchor.BOTTOM, CalloutAnchor.LEFT)
        }

        var chosenRect: Rect? = null
        for (anchor in fallbackAnchors) {
            var candidate = computeCalloutRect(pinCenter, pillW, pillH, anchor)
            // Keep label horizontally inside viewport bounds
            if (candidate.left < 6f) {
                candidate = candidate.translate(6f - candidate.left, 0f)
            } else if (candidate.right > size.width - 6f) {
                candidate = candidate.translate((size.width - 6f) - candidate.right, 0f)
            }
            val overlapsExisting = occupiedRects.any { it.overlaps(candidate) }
            if (!overlapsExisting) {
                chosenRect = candidate
                break
            }
        }

        // Always render Origin and Destination callout even in tight spots
        val finalRect = chosenRect ?: if (isOrigin || isDest) {
            computeCalloutRect(pinCenter, pillW, pillH, CalloutAnchor.BOTTOM)
        } else {
            return@forEach
        }

        occupiedRects += finalRect.inflate(2f)
        recordedCallouts += (station to finalRect)

        val isDimmed = routeSegments.hasCompleteRoute &&
            !isOrigin && !isDest &&
            station.id !in routeSegments.activeStationIds
        val baseAlpha = if (isAlwaysEligible) 1f else allLabelsAlpha
        val drawAlpha = (baseAlpha * if (isDimmed) 0.42f else 1f).coerceIn(0f, 1f)

        val borderColor = when {
            isOrigin || isDest -> TrenCheckColors.PureWhite
            else -> MapCalloutBorderColor
        }

        drawRoundRect(
            color = MapCalloutBgColor.copy(alpha = MapCalloutBgColor.alpha * drawAlpha),
            topLeft = finalRect.topLeft,
            size = Size(finalRect.width, finalRect.height),
            cornerRadius = cornerRadius,
        )
        drawRoundRect(
            color = borderColor.copy(alpha = drawAlpha),
            topLeft = finalRect.topLeft,
            size = Size(finalRect.width, finalRect.height),
            cornerRadius = cornerRadius,
            style = Stroke(width = if (isOrigin || isDest) 1.25.dp.toPx() else 1.dp.toPx()),
        )
        drawText(
            textLayoutResult = measured,
            color = TrenCheckColors.PureWhite.copy(alpha = drawAlpha),
            topLeft = Offset(finalRect.left + padH, finalRect.top + padV),
        )
    }
}
