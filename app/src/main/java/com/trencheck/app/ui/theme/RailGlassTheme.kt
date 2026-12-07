package com.trencheck.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trencheck.app.data.model.RailLine

/**
 * Line-reactive dark tinted glassmorphism palette mapped to each Metro Manila rail line.
 */
@Immutable
data class RailGlassPalette(
    val glassBaseTop: Color,
    val glassBaseBottom: Color,
    val ambientGlow: Color,
    val specularBorderStart: Color,
    val specularBorderEnd: Color,
    val innerSurface: Color,
    val innerBorder: Color,
    val activePillText: Color,
) {
    /**
     * Opaque dark tinted glass container fill for modal bottom sheets,
     * compositing [glassBaseBottom] over #080808 so the modal scrim never washes out text.
     */
    fun sheetContainerColor(): Color = glassBaseBottom.compositeOver(RailGlassColors.SheetBackdrop)
}

/**
 * High-contrast typography & backdrop helpers for content rendered on dark tinted glass.
 */
object RailGlassColors {
    val PrimaryText = Color(0xFFFFFFFF)
    val SecondaryText = Color(0xFFCBD5E1)
    val MicroLabelText = Color(0xFFB8C2CC)
    val SheetBackdrop = Color(0xFF080808)
}

object RailGlassPalettes {
    /** LRT-1 — Deep Navy & Cobalt Glass */
    val Lrt1 = RailGlassPalette(
        glassBaseTop = Color(0xE00D2142),
        glassBaseBottom = Color(0xEB071326),
        ambientGlow = Color(0x2E1D4ED8),
        specularBorderStart = Color(0x7360A5FA),
        specularBorderEnd = Color(0x401E3A8A),
        innerSurface = Color(0xBF060E1D),
        innerBorder = Color(0x4D2563EB),
        activePillText = Color(0xFF071326),
    )

    /** LRT-2 — Deep Burnt Amber & Dark Orange Glass */
    val Lrt2 = RailGlassPalette(
        glassBaseTop = Color(0xE0331607),
        glassBaseBottom = Color(0xEB1F0D04),
        ambientGlow = Color(0x2EEA580C),
        specularBorderStart = Color(0x73FB923C),
        specularBorderEnd = Color(0x407C2D12),
        innerSurface = Color(0xBF140802),
        innerBorder = Color(0x4DEA580C),
        activePillText = Color(0xFF1F0D04),
    )

    /** MRT-3 — Deep DOTr Crimson-Ruby Glass */
    val Mrt3 = RailGlassPalette(
        glassBaseTop = Color(0xE0340B16),
        glassBaseBottom = Color(0xEB18091E),
        ambientGlow = Color(0x2EE11D48),
        specularBorderStart = Color(0x73FB7185),
        specularBorderEnd = Color(0x40881337),
        innerSurface = Color(0xBF140408),
        innerBorder = Color(0x4DE11D48),
        activePillText = Color(0xFF22070D),
    )

    /** Neutral Smoked Dark Glass (used when "All" lines are shown in Select Home Station) */
    val NeutralSmoked = RailGlassPalette(
        glassBaseTop = Color(0xEE181A20),
        glassBaseBottom = Color(0xF5090A0D),
        ambientGlow = Color(0x1AFFFFFF),
        specularBorderStart = Color(0x66FFFFFF),
        specularBorderEnd = Color(0x1AFFFFFF),
        innerSurface = Color(0xBF0E1015),
        innerBorder = Color(0x2EFFFFFF),
        activePillText = Color(0xFF000000),
    )

    fun forLine(line: RailLine): RailGlassPalette = when (line) {
        RailLine.LRT_1 -> Lrt1
        RailLine.LRT_2 -> Lrt2
        RailLine.MRT_3 -> Mrt3
    }

    fun forLineCode(lineCode: String?): RailGlassPalette = forLine(railLineFromCode(lineCode))

    fun forOptionalLineCode(lineCode: String?): RailGlassPalette = when (lineCode?.trim()?.uppercase()) {
        "LRT-1", "LRT_1" -> Lrt1
        "LRT-2", "LRT_2" -> Lrt2
        "MRT-3", "MRT_3" -> Mrt3
        else -> NeutralSmoked
    }
}

fun railLineFromCode(lineCode: String?): RailLine = when (lineCode?.trim()?.uppercase()) {
    "LRT-1", "LRT_1" -> RailLine.LRT_1
    "LRT-2", "LRT_2" -> RailLine.LRT_2
    "MRT-3", "MRT_3" -> RailLine.MRT_3
    else -> RailLine.LRT_1
}

private val RailGlassColorTween = tween<Color>(
    durationMillis = 320,
    easing = FastOutSlowInEasing,
)

@Composable
fun rememberAnimatedRailGlassPalette(line: RailLine): RailGlassPalette =
    rememberAnimatedGlassPaletteTarget(RailGlassPalettes.forLine(line))

@Composable
fun rememberAnimatedRailGlassPalette(lineCode: String?): RailGlassPalette =
    rememberAnimatedRailGlassPalette(railLineFromCode(lineCode))

/**
 * Smoothly animates between neutral smoked dark glass (when [lineCode] is null / "All")
 * and line-reactive tinted glass when LRT-1, LRT-2, or MRT-3 is selected.
 */
@Composable
fun rememberAnimatedOptionalRailGlassPalette(lineCode: String?): RailGlassPalette =
    rememberAnimatedGlassPaletteTarget(RailGlassPalettes.forOptionalLineCode(lineCode))

@Composable
private fun rememberAnimatedGlassPaletteTarget(target: RailGlassPalette): RailGlassPalette {
    val glassBaseTop by animateColorAsState(
        targetValue = target.glassBaseTop,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_base_top",
    )
    val glassBaseBottom by animateColorAsState(
        targetValue = target.glassBaseBottom,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_base_bottom",
    )
    val ambientGlow by animateColorAsState(
        targetValue = target.ambientGlow,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_ambient_glow",
    )
    val specularBorderStart by animateColorAsState(
        targetValue = target.specularBorderStart,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_specular_start",
    )
    val specularBorderEnd by animateColorAsState(
        targetValue = target.specularBorderEnd,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_specular_end",
    )
    val innerSurface by animateColorAsState(
        targetValue = target.innerSurface,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_inner_surface",
    )
    val innerBorder by animateColorAsState(
        targetValue = target.innerBorder,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_inner_border",
    )
    val activePillText by animateColorAsState(
        targetValue = target.activePillText,
        animationSpec = RailGlassColorTween,
        label = "rail_glass_active_pill_text",
    )

    return RailGlassPalette(
        glassBaseTop = glassBaseTop,
        glassBaseBottom = glassBaseBottom,
        ambientGlow = ambientGlow,
        specularBorderStart = specularBorderStart,
        specularBorderEnd = specularBorderEnd,
        innerSurface = innerSurface,
        innerBorder = innerBorder,
        activePillText = activePillText,
    )
}

/**
 * Multi-layer dark tinted glassmorphic card surface:
 * 1. Base translucent linear gradient ([RailGlassPalette.glassBaseTop] -> [RailGlassPalette.glassBaseBottom])
 * 2. Subtle top-left radial refraction ([RailGlassPalette.ambientGlow] -> transparent, radius 650f)
 * 3. Specular beveled border ([RailGlassPalette.specularBorderStart] -> [RailGlassPalette.specularBorderEnd])
 */
fun Modifier.railGlassCard(
    palette: RailGlassPalette,
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.25.dp,
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = listOf(palette.glassBaseTop, palette.glassBaseBottom),
        ),
        shape = shape,
    )
    .drawBehind {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(palette.ambientGlow, Color.Transparent),
                center = Offset(0f, 0f),
                radius = 650f,
            ),
        )
    }
    .border(
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(palette.specularBorderStart, palette.specularBorderEnd),
            ),
        ),
        shape = shape,
    )

/**
 * Cross-line 2-leg transfer glass surface smoothly transitioning from
 * [originPalette] (Leg 1) to [destinationPalette] (Leg 2).
 */
fun Modifier.railTransferGlassCard(
    originPalette: RailGlassPalette,
    destinationPalette: RailGlassPalette,
    shape: Shape = RoundedCornerShape(14.dp),
    borderWidth: Dp = 1.dp,
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = listOf(originPalette.innerSurface, destinationPalette.innerSurface),
        ),
        shape = shape,
    )
    .border(
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    originPalette.specularBorderStart,
                    destinationPalette.specularBorderStart,
                ),
            ),
        ),
        shape = shape,
    )

/**
 * High-density dark tinted glass modal bottom sheet surface (~94%-96% frosted opacity over #000000
 * so underlying screen numerals never distractingly bleed through) with subtle top-left radial
 * refraction and a luminous top specular rim.
 */
fun Modifier.railGlassSheetSurface(
    palette: RailGlassPalette,
    shape: Shape,
    borderWidth: Dp = 1.25.dp,
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.glassBaseTop.copy(alpha = 0.94f),
                palette.glassBaseBottom.copy(alpha = 0.96f),
            ),
        ),
        shape = shape,
    )
    .drawBehind {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(palette.ambientGlow, Color.Transparent),
                center = Offset(0f, 0f),
                radius = 650f,
            ),
        )
    }
    .border(
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.verticalGradient(
                0.0f to palette.specularBorderStart,
                0.14f to palette.specularBorderEnd,
                0.34f to Color.Transparent,
            ),
        ),
        shape = shape,
    )

private object RailGlassBrushes {
    val SmokedDarkBaseEnabled: Brush = Brush.linearGradient(
        colors = listOf(Color(0xDB181A20), Color(0xE80B0C0F)),
    )
    val SmokedToggleTrackBase: Brush = Brush.linearGradient(
        colors = listOf(Color(0xD914161C), Color(0xEB0A0B0E)),
    )
    val SmokedDarkBaseDisabled: Brush = Brush.linearGradient(
        colors = listOf(Color(0xA6131418), Color(0xBF0A0B0D)),
    )
    val SmokedDarkBorderEnabled: Brush = Brush.linearGradient(
        colors = listOf(Color(0x59FFFFFF), Color(0x1AFFFFFF)),
    )
    val SmokedDarkBorderDisabled: Brush = Brush.linearGradient(
        colors = listOf(Color(0x26FFFFFF), Color(0x0DFFFFFF)),
    )
    val SmokedDarkSheenDefault: Brush = Brush.radialGradient(
        colors = listOf(Color(0x16FFFFFF), Color.Transparent),
        center = Offset(0f, 0f),
        radius = 520f,
    )
    val SmokedSheetBase: Brush = Brush.linearGradient(
        colors = listOf(Color(0xEB181A20), Color(0xF5090A0D)),
    )
    val SmokedSheetBorder: Brush = Brush.linearGradient(
        colors = listOf(Color(0x66FFFFFF), Color(0x1AFFFFFF)),
    )
    val SmokedSheetSheen: Brush = Brush.radialGradient(
        colors = listOf(Color(0x1AFFFFFF), Color.Transparent),
        center = Offset(0f, 0f),
        radius = 620f,
    )
    val FrostedWhiteBase: Brush = Brush.linearGradient(
        colors = listOf(Color(0xF5FFFFFF), Color(0xE0E2E8F0)),
    )
    val FrostedWhiteBorder: Brush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFFFF), Color(0x80CBD5E1)),
    )
}

/**
 * Monochrome smoked dark frosted glass modifier for Ride screen cards, secondary/disabled CTAs,
 * icon circles, and the floating bottom navigation capsule. Reuses cached static [Brush] shaders
 * whenever default tokens are used so Compose avoids per-frame shader allocations.
 */
fun Modifier.smokedDarkGlass(
    shape: Shape,
    isDisabled: Boolean = false,
    topColor: Color = if (isDisabled) Color(0xA6131418) else Color(0xDB181A20),
    bottomColor: Color = if (isDisabled) Color(0xBF0A0B0D) else Color(0xE80B0C0F),
    borderStart: Color = if (isDisabled) Color(0x26FFFFFF) else Color(0x59FFFFFF),
    borderEnd: Color = if (isDisabled) Color(0x0DFFFFFF) else Color(0x1AFFFFFF),
    borderWidth: Dp = if (isDisabled) 1.dp else 1.25.dp,
    topSheenColor: Color = Color(0x16FFFFFF),
    sheenRadius: Float = 520f,
): Modifier {
    val fillBrush = when {
        !isDisabled && topColor == Color(0xDB181A20) && bottomColor == Color(0xE80B0C0F) ->
            RailGlassBrushes.SmokedDarkBaseEnabled
        !isDisabled && topColor == Color(0xD914161C) && bottomColor == Color(0xEB0A0B0E) ->
            RailGlassBrushes.SmokedToggleTrackBase
        isDisabled && topColor == Color(0xA6131418) && bottomColor == Color(0xBF0A0B0D) ->
            RailGlassBrushes.SmokedDarkBaseDisabled
        else -> Brush.linearGradient(colors = listOf(topColor, bottomColor))
    }
    val borderBrush = when {
        !isDisabled && borderStart == Color(0x59FFFFFF) && borderEnd == Color(0x1AFFFFFF) ->
            RailGlassBrushes.SmokedDarkBorderEnabled
        isDisabled && borderStart == Color(0x26FFFFFF) && borderEnd == Color(0x0DFFFFFF) ->
            RailGlassBrushes.SmokedDarkBorderDisabled
        else -> Brush.linearGradient(colors = listOf(borderStart, borderEnd))
    }
    val sheenBrush = if (!isDisabled) {
        if (topSheenColor == Color(0x16FFFFFF) && sheenRadius == 520f) {
            RailGlassBrushes.SmokedDarkSheenDefault
        } else {
            Brush.radialGradient(
                colors = listOf(topSheenColor, Color.Transparent),
                center = Offset(0f, 0f),
                radius = sheenRadius,
            )
        }
    } else {
        null
    }

    return this
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .then(
            if (sheenBrush != null) {
                Modifier.drawBehind { drawRect(brush = sheenBrush) }
            } else {
                Modifier
            },
        )
        .border(
            border = BorderStroke(width = borderWidth, brush = borderBrush),
            shape = shape,
        )
}

/**
 * Dark smoked glassmorphic bottom sheet surface (~94% frosted opacity) backed by cached static
 * brushes for zero per-frame shader allocations.
 */
fun Modifier.smokedDarkGlassSheet(
    shape: Shape,
    borderWidth: Dp = 1.25.dp,
): Modifier = this
    .clip(shape)
    .background(brush = RailGlassBrushes.SmokedSheetBase, shape = shape)
    .drawBehind { drawRect(brush = RailGlassBrushes.SmokedSheetSheen) }
    .border(
        border = BorderStroke(width = borderWidth, brush = RailGlassBrushes.SmokedSheetBorder),
        shape = shape,
    )

/**
 * Polished frosted white crystal glass modifier for primary active pills,
 * floating nav active tab thumb, and primary glass CTAs.
 */
fun Modifier.frostedWhiteGlass(
    shape: Shape,
    borderWidth: Dp = 1.25.dp,
): Modifier = this
    .clip(shape)
    .background(brush = RailGlassBrushes.FrostedWhiteBase, shape = shape)
    .border(
        border = BorderStroke(width = borderWidth, brush = RailGlassBrushes.FrostedWhiteBorder),
        shape = shape,
    )
