package com.trencheck.app.ui.fares

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.repository.ResolvedTripFare
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable
import kotlin.math.hypot
import kotlin.math.min
import kotlinx.coroutines.launch

// Rail line colors on plain black background
private val Lrt1LineColor = Color(0xFF3B82F6) // Cobalt Blue
private val Lrt2LineColor = Color(0xFFF97316) // Amber Orange
private val Mrt3LineColor = Color(0xFFF43F5E) // Crimson-Rose
private val InterchangeConnectorColor = Color(0xCCFFFFFF)
private val MutedStationLabelColor = Color(0xFFD4D4D8)
private val FlatResetButtonFill = Color(0xFF1A1A1A)
private val MapLegendShape = RoundedCornerShape(14.dp)

// Virtual schematic diagram canvas bounds (clean metro topology)
private const val DIAGRAM_WIDTH = 1040f
private const val DIAGRAM_HEIGHT = 1380f
private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 4.2f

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

private val TERMINAL_IDS = setOf(
    "LRT1-FPJ",
    "LRT1-DRS",
    "LRT2-ANT",
    "MRT3-NAV",
)

private enum class LabelSide {
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
    TOP_RIGHT,
    BOTTOM_RIGHT,
}

@Immutable
private data class SchematicNode(
    val x: Float,
    val y: Float,
    val labelSide: LabelSide,
    val shortLabel: String? = null,
)

/**
 * Clean metro-style schematic coordinates for all 51 Metro Manila stations.
 * Even spacing prevents crowding and ensures readable, non-overlapping labels.
 */
private val SCHEMATIC_NODES: Map<String, SchematicNode> = mapOf(
    // LRT-1 (25 stations: top-right horizontal bend -> vertical north-to-south spine at x = 230)
    "LRT1-FPJ" to SchematicNode(440f, 68f, LabelSide.TOP, "FPJ"),
    "LRT1-BAL" to SchematicNode(335f, 68f, LabelSide.TOP),
    "LRT1-MON" to SchematicNode(230f, 118f, LabelSide.LEFT),
    "LRT1-5TH" to SchematicNode(230f, 170f, LabelSide.LEFT),
    "LRT1-RPA" to SchematicNode(230f, 222f, LabelSide.LEFT),
    "LRT1-ABA" to SchematicNode(230f, 274f, LabelSide.LEFT),
    "LRT1-BLU" to SchematicNode(230f, 326f, LabelSide.LEFT),
    "LRT1-TAY" to SchematicNode(230f, 378f, LabelSide.LEFT),
    "LRT1-BAM" to SchematicNode(230f, 430f, LabelSide.LEFT),
    "LRT1-DJO" to SchematicNode(230f, 482f, LabelSide.LEFT),
    "LRT1-CAR" to SchematicNode(230f, 536f, LabelSide.LEFT),
    "LRT1-CTR" to SchematicNode(230f, 590f, LabelSide.LEFT, "Central"),
    "LRT1-UNA" to SchematicNode(230f, 644f, LabelSide.LEFT, "UN Ave"),
    "LRT1-PGI" to SchematicNode(230f, 698f, LabelSide.LEFT),
    "LRT1-QUI" to SchematicNode(230f, 752f, LabelSide.LEFT),
    "LRT1-VCR" to SchematicNode(230f, 806f, LabelSide.LEFT),
    "LRT1-GPU" to SchematicNode(230f, 860f, LabelSide.LEFT),
    "LRT1-LIB" to SchematicNode(230f, 914f, LabelSide.LEFT),
    "LRT1-EDS" to SchematicNode(230f, 968f, LabelSide.LEFT),
    "LRT1-BAC" to SchematicNode(230f, 1022f, LabelSide.LEFT),
    "LRT1-RED" to SchematicNode(230f, 1076f, LabelSide.LEFT, "Redemptorist"),
    "LRT1-MIA" to SchematicNode(230f, 1130f, LabelSide.LEFT),
    "LRT1-PIT" to SchematicNode(230f, 1184f, LabelSide.LEFT),
    "LRT1-NIN" to SchematicNode(230f, 1238f, LabelSide.LEFT, "Ninoy Aquino"),
    "LRT1-DRS" to SchematicNode(230f, 1292f, LabelSide.LEFT),

    // LRT-2 (13 stations: horizontal west-to-east line at y = 482, connecting Doroteo Jose & Cubao)
    "LRT2-REC" to SchematicNode(276f, 482f, LabelSide.BOTTOM),
    "LRT2-LEG" to SchematicNode(330f, 482f, LabelSide.TOP),
    "LRT2-PUR" to SchematicNode(384f, 482f, LabelSide.BOTTOM),
    "LRT2-VMA" to SchematicNode(438f, 482f, LabelSide.TOP),
    "LRT2-JRU" to SchematicNode(492f, 482f, LabelSide.BOTTOM),
    "LRT2-GIL" to SchematicNode(546f, 482f, LabelSide.TOP),
    "LRT2-BGO" to SchematicNode(600f, 482f, LabelSide.BOTTOM, "Betty Go"),
    "LRT2-CUB" to SchematicNode(668f, 482f, LabelSide.TOP_RIGHT, "Cubao"),
    "LRT2-ANO" to SchematicNode(734f, 482f, LabelSide.BOTTOM),
    "LRT2-KAT" to SchematicNode(794f, 482f, LabelSide.TOP),
    "LRT2-SAN" to SchematicNode(854f, 482f, LabelSide.BOTTOM),
    "LRT2-MAR" to SchematicNode(914f, 482f, LabelSide.TOP, "Marikina–Pasig"),
    "LRT2-ANT" to SchematicNode(974f, 482f, LabelSide.BOTTOM),

    // MRT-3 (13 stations: vertical spine at x = 668 -> horizontal west branch at y = 968 to Taft)
    "MRT3-NAV" to SchematicNode(668f, 240f, LabelSide.RIGHT, "North Ave"),
    "MRT3-QAV" to SchematicNode(668f, 308f, LabelSide.RIGHT, "Quezon Ave"),
    "MRT3-GMA" to SchematicNode(668f, 376f, LabelSide.RIGHT, "GMA–Kamuning"),
    "MRT3-CUB" to SchematicNode(668f, 526f, LabelSide.BOTTOM_RIGHT, "Cubao"),
    "MRT3-SAN" to SchematicNode(668f, 592f, LabelSide.RIGHT, "Santolan"),
    "MRT3-ORT" to SchematicNode(668f, 654f, LabelSide.RIGHT),
    "MRT3-SHW" to SchematicNode(668f, 716f, LabelSide.RIGHT, "Shaw Blvd"),
    "MRT3-BON" to SchematicNode(668f, 778f, LabelSide.RIGHT),
    "MRT3-GUA" to SchematicNode(668f, 840f, LabelSide.RIGHT),
    "MRT3-BUE" to SchematicNode(668f, 902f, LabelSide.RIGHT),
    "MRT3-AYA" to SchematicNode(568f, 968f, LabelSide.BOTTOM),
    "MRT3-MAG" to SchematicNode(426f, 968f, LabelSide.TOP),
    "MRT3-TAF" to SchematicNode(276f, 968f, LabelSide.BOTTOM, "Taft Ave"),
)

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

private fun stationDiagramLabel(station: StationEntity): String =
    SCHEMATIC_NODES[station.id]?.shortLabel ?: station.name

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

private data class DiagramProjection(
    val viewportWidth: Float,
    val viewportHeight: Float,
    val fitScale: Float,
    val originX: Float,
    val originY: Float,
    val zoom: Float,
    val pan: Offset,
) {
    private val center = Offset(viewportWidth / 2f, viewportHeight / 2f)

    fun projectScreen(node: SchematicNode): Offset {
        val base = Offset(
            x = originX + node.x * fitScale,
            y = originY + node.y * fitScale,
        )
        return center + (base - center) * zoom + pan
    }
}

private fun buildDiagramProjection(
    viewportSize: IntSize,
    zoom: Float,
    pan: Offset,
    padHorizontalPx: Float,
    padTopPx: Float,
    padBottomPx: Float,
): DiagramProjection? {
    if (viewportSize.width <= 0 || viewportSize.height <= 0) return null
    val w = viewportSize.width.toFloat()
    val h = viewportSize.height.toFloat()
    val availW = (w - padHorizontalPx * 2f).coerceAtLeast(1f)
    val availH = (h - padTopPx - padBottomPx).coerceAtLeast(1f)
    val fitScale = min(availW / DIAGRAM_WIDTH, availH / DIAGRAM_HEIGHT)
    val drawW = DIAGRAM_WIDTH * fitScale
    val drawH = DIAGRAM_HEIGHT * fitScale
    val originX = padHorizontalPx + (availW - drawW) / 2f
    val originY = padTopPx + (availH - drawH) / 2f
    return DiagramProjection(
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
    val maxPanX = (viewportSize.width * (zoom - 1f) * 0.65f) + viewportSize.width * 0.15f
    val maxPanY = (viewportSize.height * (zoom - 1f) * 0.65f) + viewportSize.height * 0.15f
    return Offset(
        x = pan.x.coerceIn(-maxPanX, maxPanX),
        y = pan.y.coerceIn(-maxPanY, maxPanY),
    )
}

/**
 * Clean, connected Metro Manila schematic railway diagram on a plain black background.
 * Supports pinch-to-zoom, drag-to-pan, double-tap zoom/reset, and tap-to-select stations
 * with non-overlapping station names.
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

    val padHorizontalPx = with(density) { 12.dp.toPx() }
    val padTopPx = with(density) { 18.dp.toPx() }
    val padBottomPx = with(density) { 172.dp.toPx() }
    val tapHitRadiusPx = with(density) { 26.dp.toPx() }

    val zoom = zoomAnim.value
    val pan = panAnim.value

    val regularLabelStyle = remember {
        TextStyle(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            color = MutedStationLabelColor,
        )
    }
    val emphasisLabelStyle = remember {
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
            fontSize = 8.sp,
            lineHeight = 10.sp,
            letterSpacing = 0.5.sp,
            color = TrenCheckColors.PureBlack,
        )
    }

    val measuredOriginBadge = remember(textMeasurer, badgeTextStyle) {
        textMeasurer.measure("ORIGIN", style = badgeTextStyle)
    }
    val measuredExitBadge = remember(textMeasurer, badgeTextStyle) {
        textMeasurer.measure("EXIT", style = badgeTextStyle)
    }

    val lastLabelHits = remember { mutableListOf<Pair<StationEntity, Rect>>() }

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
                            val proj = buildDiagramProjection(
                                viewportSize = viewportSize,
                                zoom = zoomAnim.value,
                                pan = panAnim.value,
                                padHorizontalPx = padHorizontalPx,
                                padTopPx = padTopPx,
                                padBottomPx = padBottomPx,
                            ) ?: return@detectTapGestures

                            var nearestStation: StationEntity? = null
                            var nearestDist = tapHitRadiusPx
                            currentStations.forEach { station ->
                                val node = SCHEMATIC_NODES[station.id] ?: return@forEach
                                val screenPos = proj.projectScreen(node)
                                val dist = hypot(
                                    (tapOffset.x - screenPos.x).toDouble(),
                                    (tapOffset.y - screenPos.y).toDouble(),
                                ).toFloat()
                                if (dist < nearestDist) {
                                    nearestDist = dist
                                    nearestStation = station
                                }
                            }

                            if (nearestStation == null) {
                                nearestStation = lastLabelHits
                                    .firstOrNull { (_, rect) -> rect.inflate(8f).contains(tapOffset) }
                                    ?.first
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
                                    val targetZoom = 2.4f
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
            val proj = buildDiagramProjection(
                viewportSize = IntSize(size.width.toInt(), size.height.toInt()),
                zoom = zoom,
                pan = pan,
                padHorizontalPx = padHorizontalPx,
                padTopPx = padTopPx,
                padBottomPx = padBottomPx,
            ) ?: return@Canvas

            // 1. Connected schematic rail lines & interchange connectors
            drawSchematicLines(
                proj = proj,
                stationsByLine = stationsByLine,
                stationsById = stationsById,
                routeSegments = routeSegments,
            )

            // 2. Station nodes
            drawSchematicStationNodes(
                proj = proj,
                stations = allStations,
                originStationId = originStationId,
                destinationStationId = destinationStationId,
                routeSegments = routeSegments,
            )

            // 3. Collision-free plain station names & ORIGIN / EXIT markers
            lastLabelHits.clear()
            drawSchematicLabels(
                proj = proj,
                stations = allStations,
                originStationId = originStationId,
                destinationStationId = destinationStationId,
                routeSegments = routeSegments,
                textMeasurer = textMeasurer,
                regularLabelStyle = regularLabelStyle,
                emphasisLabelStyle = emphasisLabelStyle,
                measuredOriginBadge = measuredOriginBadge,
                measuredExitBadge = measuredExitBadge,
                recordedHits = lastLabelHits,
            )
        }

        // Top-Left Compact Flat Legend
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 12.dp)
                .smokedDarkGlass(shape = MapLegendShape)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            DiagramLegendRow(lineCode = "LRT-1", color = Lrt1LineColor)
            DiagramLegendRow(lineCode = "LRT-2", color = Lrt2LineColor)
            DiagramLegendRow(lineCode = "MRT-3", color = Mrt3LineColor)
        }

        // Top-Right Flat Circular Reset-Camera Button (no outline)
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
                    .background(FlatResetButtonFill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CenterFocusStrong,
                    contentDescription = "Reset diagram view",
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun DiagramLegendRow(
    lineCode: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(3.5.dp)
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

private fun DrawScope.drawSchematicLines(
    proj: DiagramProjection,
    stationsByLine: Map<String, List<StationEntity>>,
    stationsById: Map<String, StationEntity>,
    routeSegments: ActiveRouteSegments,
) {
    val zoomScale = proj.zoom.coerceIn(1f, 2.2f)
    val baseStroke = 3.5.dp.toPx() * (0.85f + 0.15f * zoomScale)
    val activeStroke = 5.dp.toPx() * (0.85f + 0.15f * zoomScale)
    val hasRoute = routeSegments.hasCompleteRoute

    // Draw each rail line segment
    listOf("LRT-1", "LRT-2", "MRT-3").forEach { lineCode ->
        val ordered = stationsByLine[lineCode].orEmpty()
        if (ordered.size < 2) return@forEach
        val baseColor = lineColorFor(lineCode)

        for (i in 0 until ordered.lastIndex) {
            val a = ordered[i]
            val b = ordered[i + 1]
            val nodeA = SCHEMATIC_NODES[a.id] ?: continue
            val nodeB = SCHEMATIC_NODES[b.id] ?: continue
            val pA = proj.projectScreen(nodeA)
            val pB = proj.projectScreen(nodeB)

            val isActiveEdge = !hasRoute || (a.id to b.id) in routeSegments.activeEdges
            val strokeColor = if (isActiveEdge) baseColor else baseColor.copy(alpha = 0.25f)
            val strokeW = if (hasRoute && isActiveEdge) activeStroke else baseStroke

            val path = Path().apply {
                moveTo(pA.x, pA.y)
                lineTo(pB.x, pB.y)
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }

    // Draw interchange transfer connectors between connected lines
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
    INTERCHANGE_PAIRS.forEach { (idA, idB) ->
        if (!stationsById.containsKey(idA) || !stationsById.containsKey(idB)) return@forEach
        val nodeA = SCHEMATIC_NODES[idA] ?: return@forEach
        val nodeB = SCHEMATIC_NODES[idB] ?: return@forEach
        val pA = proj.projectScreen(nodeA)
        val pB = proj.projectScreen(nodeB)

        val isActiveTransfer = routeSegments.activeTransferPair?.let { (ta, tb) ->
            (ta == idA && tb == idB) || (ta == idB && tb == idA)
        } == true

        drawLine(
            color = if (isActiveTransfer) {
                TrenCheckColors.PureWhite
            } else if (hasRoute) {
                InterchangeConnectorColor.copy(alpha = 0.30f)
            } else {
                InterchangeConnectorColor
            },
            start = pA,
            end = pB,
            strokeWidth = if (isActiveTransfer) 3.dp.toPx() else 2.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = if (isActiveTransfer) null else dashEffect,
        )
    }
}

private fun DrawScope.drawSchematicStationNodes(
    proj: DiagramProjection,
    stations: List<StationEntity>,
    originStationId: String?,
    destinationStationId: String?,
    routeSegments: ActiveRouteSegments,
) {
    val hasRoute = routeSegments.hasCompleteRoute
    val stdRadius = 3.5.dp.toPx()
    val hubRadius = 5.dp.toPx()
    val selectedRadius = 6.5.dp.toPx()

    stations.forEach { station ->
        val node = SCHEMATIC_NODES[station.id] ?: return@forEach
        val pos = proj.projectScreen(node)
        val lineColor = lineColorFor(station.lineCode)
        val isOrigin = station.id == originStationId
        val isDest = station.id == destinationStationId
        val isHub = station.id in INTERCHANGE_HUB_IDS
        val isOnRoute = !hasRoute || station.id in routeSegments.activeStationIds || isOrigin || isDest

        when {
            isOrigin || isDest -> {
                drawCircle(
                    color = TrenCheckColors.PureWhite.copy(alpha = 0.25f),
                    radius = selectedRadius + 4.dp.toPx(),
                    center = pos,
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite,
                    radius = selectedRadius,
                    center = pos,
                )
                drawCircle(
                    color = lineColor,
                    radius = selectedRadius - 2.dp.toPx(),
                    center = pos,
                )
            }

            isHub -> {
                val alpha = if (isOnRoute) 1f else 0.35f
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = hubRadius,
                    center = pos,
                )
                drawCircle(
                    color = TrenCheckColors.PureWhite.copy(alpha = alpha),
                    radius = hubRadius,
                    center = pos,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            else -> {
                val alpha = if (isOnRoute) 1f else 0.30f
                drawCircle(
                    color = TrenCheckColors.PureBlack,
                    radius = stdRadius,
                    center = pos,
                )
                drawCircle(
                    color = lineColor.copy(alpha = alpha),
                    radius = stdRadius,
                    center = pos,
                    style = Stroke(width = 1.75.dp.toPx()),
                )
            }
        }
    }
}

private fun DrawScope.drawSchematicLabels(
    proj: DiagramProjection,
    stations: List<StationEntity>,
    originStationId: String?,
    destinationStationId: String?,
    routeSegments: ActiveRouteSegments,
    textMeasurer: TextMeasurer,
    regularLabelStyle: TextStyle,
    emphasisLabelStyle: TextStyle,
    measuredOriginBadge: TextLayoutResult,
    measuredExitBadge: TextLayoutResult,
    recordedHits: MutableList<Pair<StationEntity, Rect>>,
) {
    val hasRoute = routeSegments.hasCompleteRoute
    val occupiedRects = mutableListOf<Rect>()
    val marginPx = 7.dp.toPx()
    val collisionPadPx = 3.dp.toPx()

    // Priority order: Origin/Destination -> Interchanges -> Terminals -> Active Route -> All other stations
    val prioritized = stations.sortedBy { station ->
        when {
            station.id == originStationId || station.id == destinationStationId -> 0
            station.id in INTERCHANGE_HUB_IDS -> 1
            station.id in TERMINAL_IDS -> 2
            hasRoute && station.id in routeSegments.activeStationIds -> 3
            else -> 4
        }
    }

    prioritized.forEach { station ->
        val node = SCHEMATIC_NODES[station.id] ?: return@forEach
        val pos = proj.projectScreen(node)

        // Skip stations completely off-screen
        if (pos.x < -120f || pos.x > size.width + 120f || pos.y < -60f || pos.y > size.height + 60f) {
            return@forEach
        }

        val isOrigin = station.id == originStationId
        val isDest = station.id == destinationStationId
        val isSelected = isOrigin || isDest
        val isImportant = isSelected || station.id in INTERCHANGE_HUB_IDS || station.id in TERMINAL_IDS
        val isOnRoute = !hasRoute || station.id in routeSegments.activeStationIds || isSelected

        val style = if (isImportant) {
            emphasisLabelStyle
        } else if (isOnRoute) {
            regularLabelStyle
        } else {
            regularLabelStyle.copy(color = MutedStationLabelColor.copy(alpha = 0.35f))
        }

        val labelText = stationDiagramLabel(station)
        val layout = textMeasurer.measure(labelText, style = style)
        val tw = layout.size.width.toFloat()
        val th = layout.size.height.toFloat()

        val labelTopLeft = when (node.labelSide) {
            LabelSide.LEFT -> Offset(pos.x - marginPx - tw, pos.y - th / 2f)
            LabelSide.RIGHT -> Offset(pos.x + marginPx, pos.y - th / 2f)
            LabelSide.TOP -> Offset(pos.x - tw / 2f, pos.y - marginPx - th)
            LabelSide.BOTTOM -> Offset(pos.x - tw / 2f, pos.y + marginPx)
            LabelSide.TOP_RIGHT -> Offset(pos.x + marginPx, pos.y - marginPx - th * 0.7f)
            LabelSide.BOTTOM_RIGHT -> Offset(pos.x + marginPx, pos.y + marginPx * 0.6f)
        }

        val labelRect = Rect(
            left = labelTopLeft.x,
            top = labelTopLeft.y,
            right = labelTopLeft.x + tw,
            bottom = labelTopLeft.y + th,
        )
        val paddedRect = labelRect.inflate(collisionPadPx)

        // Always draw Origin & Destination; for all other stations, skip if it would overlap an existing label
        if (!isSelected && occupiedRects.any { it.overlaps(paddedRect) }) {
            return@forEach
        }

        occupiedRects += paddedRect
        recordedHits += (station to labelRect)

        drawText(
            textLayoutResult = layout,
            topLeft = labelTopLeft,
        )

        if (isOrigin || isDest) {
            val badgeLayout = if (isOrigin) measuredOriginBadge else measuredExitBadge
            val padH = 5.dp.toPx()
            val padV = 2.dp.toPx()
            val bw = badgeLayout.size.width + padH * 2f
            val bh = badgeLayout.size.height + padV * 2f
            val badgeX = (pos.x - bw / 2f).coerceIn(6f, (size.width - bw - 6f).coerceAtLeast(6f))
            val badgeY = (pos.y - 11.dp.toPx() - bh).coerceAtLeast(6f)
            val badgeRect = Rect(badgeX, badgeY, badgeX + bw, badgeY + bh)
            occupiedRects += badgeRect.inflate(collisionPadPx)

            drawRoundRect(
                color = TrenCheckColors.PureWhite,
                topLeft = Offset(badgeX, badgeY),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(bh / 2f, bh / 2f),
            )
            drawText(
                textLayoutResult = badgeLayout,
                topLeft = Offset(badgeX + padH, badgeY + padV),
            )
        }
    }
}
