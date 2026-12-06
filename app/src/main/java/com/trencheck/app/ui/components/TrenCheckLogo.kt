package com.trencheck.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

/**
 * Pure white (#FFFFFF) line-art emblem of TrenCheck on a pure black (#000000) background:
 * - Front-facing rounded-rectangle train cab
 * - Horizontal route indicator bar at the top
 * - Wide rounded-rectangle windshield
 * - Two angled trapezoid headlights flanking a bold centered checkmark on the lower nose
 * - Two angled rail tracks crossed by two horizontal sleepers underneath
 */
@Composable
fun TrenCheckLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    contentDescriptionText: String? = "TrenCheck logo",
) {
    Canvas(
        modifier = modifier
            .size(size)
            .background(TrenCheckColors.PureBlack)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val unit = minOf(w, h)
        val xOffset = (w - unit) / 2f
        val yOffset = (h - unit) / 2f

        fun px(xFraction: Float): Float = xOffset + unit * xFraction
        fun py(yFraction: Float): Float = yOffset + unit * yFraction

        val white = TrenCheckColors.PureWhite
        val cabStroke = unit * 0.048f
        val windshieldStroke = unit * 0.038f
        val checkmarkStroke = unit * 0.052f
        val railStroke = unit * 0.044f
        val sleeperStroke = unit * 0.038f

        // 1. Pure black canvas background
        drawRect(color = TrenCheckColors.PureBlack)

        // 2. Front-facing rounded-rectangle train cab
        val cabLeft = px(0.20f)
        val cabTop = py(0.08f)
        val cabWidth = unit * 0.60f
        val cabHeight = unit * 0.63f
        drawRoundRect(
            color = white,
            topLeft = Offset(cabLeft, cabTop),
            size = Size(cabWidth, cabHeight),
            cornerRadius = CornerRadius(unit * 0.125f, unit * 0.125f),
            style = Stroke(
                width = cabStroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // 3. Horizontal route indicator bar at top of cab
        drawRoundRect(
            color = white,
            topLeft = Offset(px(0.365f), py(0.148f)),
            size = Size(unit * 0.27f, unit * 0.046f),
            cornerRadius = CornerRadius(unit * 0.023f, unit * 0.023f),
            style = Fill,
        )

        // 4. Wide rounded-rectangle windshield
        drawRoundRect(
            color = white,
            topLeft = Offset(px(0.285f), py(0.245f)),
            size = Size(unit * 0.43f, unit * 0.21f),
            cornerRadius = CornerRadius(unit * 0.055f, unit * 0.055f),
            style = Stroke(
                width = windshieldStroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // 5a. Left angled trapezoid headlight
        val leftHeadlight = Path().apply {
            moveTo(px(0.275f), py(0.530f))
            lineTo(px(0.380f), py(0.556f))
            lineTo(px(0.366f), py(0.624f))
            lineTo(px(0.275f), py(0.608f))
            close()
        }
        drawPath(path = leftHeadlight, color = white, style = Fill)

        // 5b. Right angled trapezoid headlight (mirrored)
        val rightHeadlight = Path().apply {
            moveTo(px(0.725f), py(0.530f))
            lineTo(px(0.620f), py(0.556f))
            lineTo(px(0.634f), py(0.624f))
            lineTo(px(0.725f), py(0.608f))
            close()
        }
        drawPath(path = rightHeadlight, color = white, style = Fill)

        // 5c. Bold centered checkmark (✓) on lower nose between headlights
        val checkmarkPath = Path().apply {
            moveTo(px(0.425f), py(0.585f))
            lineTo(px(0.482f), py(0.640f))
            lineTo(px(0.585f), py(0.520f))
        }
        drawPath(
            path = checkmarkPath,
            color = white,
            style = Stroke(
                width = checkmarkStroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // 6a. Two angled rail tracks underneath cab
        drawLine(
            color = white,
            start = Offset(px(0.355f), py(0.715f)),
            end = Offset(px(0.235f), py(0.935f)),
            strokeWidth = railStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = white,
            start = Offset(px(0.645f), py(0.715f)),
            end = Offset(px(0.765f), py(0.935f)),
            strokeWidth = railStroke,
            cap = StrokeCap.Round,
        )

        // 6b. Two horizontal sleepers crossing the rail tracks
        drawLine(
            color = white,
            start = Offset(px(0.265f), py(0.795f)),
            end = Offset(px(0.735f), py(0.795f)),
            strokeWidth = sleeperStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = white,
            start = Offset(px(0.205f), py(0.885f)),
            end = Offset(px(0.795f), py(0.885f)),
            strokeWidth = sleeperStroke * 1.08f,
            cap = StrokeCap.Round,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TrenCheckLogoPreview() {
    TrenCheckTheme {
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(TrenCheckColors.PureBlack),
            contentAlignment = Alignment.Center,
        ) {
            TrenCheckLogo(size = 108.dp)
        }
    }
}
