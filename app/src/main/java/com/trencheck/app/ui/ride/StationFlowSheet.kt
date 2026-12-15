package com.trencheck.app.ui.ride

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily

private val TransferBadgeSurface = Color(0xFF0A0A0A)
private val TransferBadgeShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StationFlowSheet(
    origin: StationEntity,
    destination: StationEntity,
    totalStops: Int,
    steps: List<RouteFlowStep>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var replayTrigger by remember { mutableIntStateOf(0) }
    val progressAnim = remember { Animatable(0f) }

    val durationMillis = remember(steps.size) {
        (2400 + (steps.size * 35)).coerceIn(2400, 3200)
    }

    LaunchedEffect(steps, replayTrigger) {
        progressAnim.snapTo(0f)
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "flow_ambient")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ambient_pulse",
    )
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "transfer_dash_phase",
    )

    val progress = progressAnim.value
    val stopsLabel = "$totalStops ${if (totalStops == 1) "stop" else "stops"}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.FlatCardSurface,
        contentColor = TrenCheckColors.PureWhite,
        scrimColor = TrenCheckColors.SheetScrim,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f),
        ) {
            // Sheet Header: Title + Subtitle + Replay pill button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Route Flow",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${origin.name} → ${destination.name} · $stopsLabel",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = TrenCheckColors.SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 48.dp touch target wrapping clean CircleShape Replay pill
                val replayInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(
                            interactionSource = replayInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = { replayTrigger++ },
                        ),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = TrenCheckColors.PureBlack,
                        border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Replay route animation",
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Replay",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = TrenCheckColors.PureWhite,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 48.dp,
                ),
            ) {
                itemsIndexed(
                    items = steps,
                    key = { index, step ->
                        when (step) {
                            is RouteFlowStep.BoardOrigin -> "board_${step.station.id}"
                            is RouteFlowStep.IntermediateStop -> "stop_${index}_${step.station.id}"
                            is RouteFlowStep.LineTransfer -> "transfer_${step.fromStation.id}_${step.toStation.id}"
                            is RouteFlowStep.ArriveDestination -> "arrive_${step.station.id}"
                        }
                    },
                ) { index, step ->
                    val isTransferEntry = index > 0 && steps[index - 1] is RouteFlowStep.LineTransfer
                    RouteFlowStepRow(
                        step = step,
                        index = index,
                        lastIndex = steps.lastIndex,
                        isTransferEntry = isTransferEntry,
                        progress = progress,
                        ambientPulse = ambientPulse,
                        dashPhase = dashPhase,
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteFlowStepRow(
    step: RouteFlowStep,
    index: Int,
    lastIndex: Int,
    isTransferEntry: Boolean,
    progress: Float,
    ambientPulse: Float,
    dashPhase: Float,
) {
    val nodePos = if (lastIndex <= 0) 1f else index.toFloat() / lastIndex.toFloat()
    val topPos = if (index == 0 || lastIndex <= 0) 0f else (index - 0.5f) / lastIndex.toFloat()
    val bottomPos = if (index == lastIndex || lastIndex <= 0) 1f else (index + 0.5f) / lastIndex.toFloat()

    val topSpan = (nodePos - topPos).coerceAtLeast(0.0001f)
    val bottomSpan = (bottomPos - nodePos).coerceAtLeast(0.0001f)
    val totalSpan = (bottomPos - topPos).coerceAtLeast(0.0001f)

    val topFill = if (index == 0) 0f else ((progress - topPos) / topSpan).coerceIn(0f, 1f)
    val bottomFill = if (index == lastIndex) 0f else ((progress - nodePos) / bottomSpan).coerceIn(0f, 1f)
    val fullRowFill = ((progress - topPos) / totalSpan).coerceIn(0f, 1f)

    val rowAlpha = if (index == 0) {
        1f
    } else {
        0.45f + 0.55f * ((progress - (nodePos - 0.05f)) / 0.07f).coerceIn(0f, 1f)
    }

    val isPulseInRow = progress > 0f && progress < 1f && progress >= topPos && progress <= bottomPos
    val isReached = progress >= nodePos - 0.005f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left 40.dp vertical rail track & animated pulse
        Canvas(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight(),
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val strokePx = 2.5.dp.toPx()

            when (step) {
                is RouteFlowStep.LineTransfer -> {
                    val dashEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(12f, 10f),
                        phase = -dashPhase,
                    )
                    // Base dashed transfer line
                    drawLine(
                        color = TrenCheckColors.HairlineBorder,
                        start = Offset(cx, 0f),
                        end = Offset(cx, size.height),
                        strokeWidth = strokePx,
                        pathEffect = dashEffect,
                    )
                    // Animated illuminated dashed transfer line
                    if (fullRowFill > 0f) {
                        drawLine(
                            color = TrenCheckColors.PureWhite,
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height * fullRowFill),
                            strokeWidth = strokePx,
                            pathEffect = dashEffect,
                        )
                    }
                    if (isPulseInRow) {
                        val pulseY = size.height * fullRowFill
                        drawCircle(
                            color = TrenCheckColors.PureWhite.copy(alpha = 0.28f),
                            radius = 8.dp.toPx(),
                            center = Offset(cx, pulseY),
                        )
                        drawCircle(
                            color = TrenCheckColors.PureWhite,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, pulseY),
                        )
                    }
                }

                else -> {
                    // Top half of solid rail track
                    if (index > 0) {
                        drawLine(
                            color = TrenCheckColors.HairlineBorder,
                            start = Offset(cx, 0f),
                            end = Offset(cx, cy),
                            strokeWidth = strokePx,
                        )
                        if (topFill > 0f) {
                            drawLine(
                                color = TrenCheckColors.PureWhite,
                                start = Offset(cx, 0f),
                                end = Offset(cx, cy * topFill),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Bottom half of solid rail track
                    if (index < lastIndex) {
                        drawLine(
                            color = TrenCheckColors.HairlineBorder,
                            start = Offset(cx, cy),
                            end = Offset(cx, size.height),
                            strokeWidth = strokePx,
                        )
                        if (bottomFill > 0f) {
                            drawLine(
                                color = TrenCheckColors.PureWhite,
                                start = Offset(cx, cy),
                                end = Offset(cx, cy + (size.height - cy) * bottomFill),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Moving white train pulse dot gliding smoothly from node to node
                    if (isPulseInRow) {
                        val pulseY = if (progress <= nodePos && index > 0) {
                            cy * topFill
                        } else if (index < lastIndex) {
                            cy + (size.height - cy) * bottomFill
                        } else {
                            cy
                        }
                        drawCircle(
                            color = TrenCheckColors.PureWhite.copy(alpha = 0.30f),
                            radius = 9.dp.toPx(),
                            center = Offset(cx, pulseY),
                        )
                        drawCircle(
                            color = TrenCheckColors.PureWhite,
                            radius = 4.5.dp.toPx(),
                            center = Offset(cx, pulseY),
                        )
                    }

                    // Station node
                    when (step) {
                        is RouteFlowStep.BoardOrigin -> {
                            drawCircle(
                                color = TrenCheckColors.PureWhite,
                                radius = 6.dp.toPx(), // 12.dp filled circle
                                center = Offset(cx, cy),
                            )
                        }

                        is RouteFlowStep.IntermediateStop -> {
                            val ringColor = if (isReached) {
                                TrenCheckColors.PureWhite
                            } else {
                                TrenCheckColors.HairlineBorder
                            }
                            drawCircle(
                                color = TrenCheckColors.CardSurface,
                                radius = 4.dp.toPx(), // 8.dp circle
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = ringColor,
                                radius = 4.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }

                        is RouteFlowStep.ArriveDestination -> {
                            // Ambient breathing pulse once the train arrives at destination
                            if (progress >= 0.99f) {
                                drawCircle(
                                    color = TrenCheckColors.PureWhite.copy(alpha = ambientPulse * 0.45f),
                                    radius = 11.dp.toPx(),
                                    center = Offset(cx, cy),
                                )
                            }
                            val targetColor = if (isReached) {
                                TrenCheckColors.PureWhite
                            } else {
                                TrenCheckColors.SecondaryText
                            }
                            drawCircle(
                                color = TrenCheckColors.CardSurface,
                                radius = 7.dp.toPx(), // 14.dp outer ring
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = targetColor,
                                radius = 7.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.dp.toPx()),
                            )
                            drawCircle(
                                color = targetColor,
                                radius = 3.dp.toPx(),
                                center = Offset(cx, cy),
                            )
                        }

                        is RouteFlowStep.LineTransfer -> Unit
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right station / transfer content illuminated sequentially
        Box(
            modifier = Modifier
                .weight(1f)
                .alpha(rowAlpha)
                .padding(vertical = 8.dp),
        ) {
            when (step) {
                is RouteFlowStep.BoardOrigin -> {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TrainLineIcon(lineCode = step.station.lineCode, size = 20.dp)
                            FlowPillBadge(text = "BOARD", inverted = true)
                            Text(
                                text = step.station.lineCode,
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp,
                                color = TrenCheckColors.SecondaryText,
                            )
                        }
                        Text(
                            text = step.station.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                is RouteFlowStep.IntermediateStop -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isTransferEntry) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TrainLineIcon(lineCode = step.station.lineCode, size = 20.dp)
                                FlowPillBadge(text = "LEG 2", inverted = false)
                                Text(
                                    text = step.station.lineCode,
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp,
                                    color = TrenCheckColors.SecondaryText,
                                )
                            }
                        }
                        Text(
                            text = step.station.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = if (step.isPreExitAlertStop || isTransferEntry) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            fontSize = if (isTransferEntry) 15.sp else 14.sp,
                            lineHeight = 19.sp,
                            color = if (step.isPreExitAlertStop || isTransferEntry) {
                                TrenCheckColors.PureWhite
                            } else {
                                TrenCheckColors.SecondaryText
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (step.isPreExitAlertStop) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(TrenCheckColors.PureBlack)
                                    .border(1.dp, TrenCheckColors.PureWhite, CircleShape)
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "1 stop before exit",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.4.sp,
                                    color = TrenCheckColors.PureWhite,
                                )
                            }
                        }
                    }
                }

                is RouteFlowStep.LineTransfer -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TransferBadgeShape)
                            .background(TransferBadgeSurface)
                            .border(1.dp, TrenCheckColors.HairlineBorder, TransferBadgeShape)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "↔ Walk via ${step.landmark} · Tap in for Leg 2",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                }

                is RouteFlowStep.ArriveDestination -> {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TrainLineIcon(lineCode = step.station.lineCode, size = 20.dp)
                            FlowPillBadge(text = "EXIT", inverted = true)
                            Text(
                                text = step.station.lineCode,
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp,
                                color = TrenCheckColors.SecondaryText,
                            )
                        }
                        Text(
                            text = step.station.name,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowPillBadge(
    text: String,
    inverted: Boolean,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (inverted) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack)
            .border(
                width = 1.dp,
                color = if (inverted) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                shape = CircleShape,
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            color = if (inverted) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        )
    }
}
