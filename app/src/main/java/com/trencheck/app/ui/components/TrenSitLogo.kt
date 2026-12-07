package com.trencheck.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

private val BadgeFillBase = Color(0xFF11141C)
private val BadgeFillTop = Color(0xFF181C24)
private val BadgeFillBottom = Color(0xFF090B10)
private val BadgeBorderColor = Color(0xFF334155)
private val EmblemCutoutDark = Color(0xFF0E121A)
private val EmblemSeatSilver = Color(0xFFE2E8F0)

// Exact Metro Manila tri-color rail palette
private val Lrt1Highlight = Color(0xFF60A5FA)
private val Lrt1Core = Color(0xFF3B82F6)
private val Lrt1Deep = Color(0xFF1D4ED8)

private val Lrt2Highlight = Color(0xFFFB923C)
private val Lrt2Core = Color(0xFFF97316)
private val Lrt2Deep = Color(0xFFEA580C)

private val Mrt3Highlight = Color(0xFFFB7185)
private val Mrt3Core = Color(0xFFF43F5E)
private val Mrt3Deep = Color(0xFFE11D48)

/**
 * 3D dark smoked glassmorphic TrenSit header & brand badge:
 * - Rounded dark smoked glass tile (#11141C base, 1.dp #334155 border, subtle specular sheen)
 * - Minimalist #FFFFFF front-facing metro train cab nestled in an ergonomic #E2E8F0 commuter seat
 * - Three glowing pill-rounded Metro Manila rail bars underneath:
 *   LRT-1 Cobalt Blue (#3B82F6), LRT-2 Amber Orange (#F97316), MRT-3 DOTr Crimson-Ruby (#F43F5E)
 */
@Composable
fun TrenSitLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    contentDescriptionText: String? = "TrenSit logo",
) {
    val badgeShape = RoundedCornerShape(
        size = if (size <= 32.dp) 8.dp else size * (8f / 28f),
    )

    Canvas(
        modifier = modifier
            .size(size)
            .clip(badgeShape)
            .background(BadgeFillBase)
            .border(1.dp, BadgeBorderColor, badgeShape)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val u = minOf(w, h)
        val ox = (w - u) / 2f
        val oy = (h - u) / 2f

        fun px(f: Float): Float = ox + u * f
        fun py(f: Float): Float = oy + u * f

        // 1. Dark smoked glass gradient fill + subtle top-left refraction sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(BadgeFillTop, BadgeFillBase, BadgeFillBottom),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x22FFFFFF), Color.Transparent),
                center = Offset(px(0.15f), py(0.12f)),
                radius = u * 0.72f,
            ),
        )

        // 2. Minimalist White Metro Train Cab (upper-middle)
        val cabLeft = px(0.265f)
        val cabTop = py(0.135f)
        val cabWidth = u * 0.470f
        val cabHeight = u * 0.355f
        drawRoundRect(
            color = TrenCheckColors.PureWhite,
            topLeft = Offset(cabLeft, cabTop),
            size = Size(cabWidth, cabHeight),
            cornerRadius = CornerRadius(u * 0.105f, u * 0.105f),
            style = Fill,
        )

        // Inner windshield / ergonomic headrest cutout
        drawRoundRect(
            color = EmblemCutoutDark,
            topLeft = Offset(px(0.340f), py(0.215f)),
            size = Size(u * 0.320f, u * 0.165f),
            cornerRadius = CornerRadius(u * 0.045f, u * 0.045f),
            style = Fill,
        )

        // Subtle #E2E8F0 inner windshield/headrest highlight strip
        drawRoundRect(
            color = EmblemSeatSilver.copy(alpha = 0.36f),
            topLeft = Offset(px(0.382f), py(0.240f)),
            size = Size(u * 0.236f, u * 0.038f),
            cornerRadius = CornerRadius(u * 0.019f, u * 0.019f),
            style = Fill,
        )

        // Dual crisp front headlights on lower cab apron
        drawRoundRect(
            color = EmblemCutoutDark,
            topLeft = Offset(px(0.335f), py(0.415f)),
            size = Size(u * 0.082f, u * 0.040f),
            cornerRadius = CornerRadius(u * 0.020f, u * 0.020f),
            style = Fill,
        )
        drawRoundRect(
            color = EmblemCutoutDark,
            topLeft = Offset(px(0.583f), py(0.415f)),
            size = Size(u * 0.082f, u * 0.040f),
            cornerRadius = CornerRadius(u * 0.020f, u * 0.020f),
            style = Fill,
        )

        // 3. Ergonomic Commuter Seat Cradle & Armrests underneath the cab (#E2E8F0)
        val seatStroke = u * 0.064f
        val seatPath = Path().apply {
            moveTo(px(0.215f), py(0.395f))
            lineTo(px(0.215f), py(0.510f))
            quadraticTo(px(0.215f), py(0.562f), px(0.275f), py(0.562f))
            lineTo(px(0.725f), py(0.562f))
            quadraticTo(px(0.785f), py(0.562f), px(0.785f), py(0.510f))
            lineTo(px(0.785f), py(0.395f))
        }
        drawPath(
            path = seatPath,
            color = EmblemSeatSilver,
            style = Stroke(
                width = seatStroke,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // 4. Three Glowing Metro Manila Rail Bars (LRT-1 Blue, LRT-2 Orange, MRT-3 Crimson)
        val barHeight = u * 0.062f
        val barRadius = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Helper for subtle glow + luminous gradient rail bar
        fun drawRailBar(
            leftFrac: Float,
            rightFrac: Float,
            topFrac: Float,
            highlight: Color,
            core: Color,
            deep: Color,
        ) {
            val left = px(leftFrac)
            val right = px(rightFrac)
            val top = py(topFrac)
            val width = right - left

            // Soft underglow
            drawRoundRect(
                color = core.copy(alpha = 0.32f),
                topLeft = Offset(left - u * 0.02f, top - u * 0.015f),
                size = Size(width + u * 0.04f, barHeight + u * 0.03f),
                cornerRadius = CornerRadius((barHeight + u * 0.03f) / 2f, (barHeight + u * 0.03f) / 2f),
                style = Fill,
            )

            // Crisp pill bar
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(highlight, core, deep),
                    start = Offset(left, top),
                    end = Offset(right, top + barHeight),
                ),
                topLeft = Offset(left, top),
                size = Size(width, barHeight),
                cornerRadius = barRadius,
                style = Fill,
            )
        }

        // Top: LRT-1 Cobalt Blue
        drawRailBar(
            leftFrac = 0.215f,
            rightFrac = 0.785f,
            topFrac = 0.650f,
            highlight = Lrt1Highlight,
            core = Lrt1Core,
            deep = Lrt1Deep,
        )

        // Middle: LRT-2 Amber Orange
        drawRailBar(
            leftFrac = 0.175f,
            rightFrac = 0.825f,
            topFrac = 0.742f,
            highlight = Lrt2Highlight,
            core = Lrt2Core,
            deep = Lrt2Deep,
        )

        // Bottom: MRT-3 DOTr Crimson-Ruby
        drawRailBar(
            leftFrac = 0.135f,
            rightFrac = 0.865f,
            topFrac = 0.834f,
            highlight = Mrt3Highlight,
            core = Mrt3Core,
            deep = Mrt3Deep,
        )
    }
}

/**
 * Backward-compatible alias delegating to [TrenSitLogo].
 */
@Composable
fun TrenCheckLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    contentDescriptionText: String? = "TrenSit logo",
) {
    TrenSitLogo(
        modifier = modifier,
        size = size,
        contentDescriptionText = contentDescriptionText,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TrenSitLogoPreview() {
    TrenCheckTheme {
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(TrenCheckColors.PureBlack),
            contentAlignment = Alignment.Center,
        ) {
            TrenSitLogo(size = 88.dp)
        }
    }
}
