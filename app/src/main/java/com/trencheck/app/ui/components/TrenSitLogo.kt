package com.trencheck.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

// Pure OLED high-contrast palette synced with ic_launcher_foreground.xml
private val Lrt1CobaltBlue = Color(0xFF3B82F6)
private val Lrt2AmberOrange = Color(0xFFF97316)
private val Mrt3CrimsonRuby = Color(0xFFF43F5E)

// Exact 108x108 viewport vector path data synced with res/drawable/ic_launcher_foreground.xml
private const val CAB_CUTOUT_PATH_DATA =
    "M54.00,31.36 L55.28,31.37 L56.48,31.42 L57.61,31.50 L58.67,31.62 L59.67,31.77 " +
        "L60.59,31.96 L61.46,32.19 L62.25,32.46 L62.99,32.76 L63.67,33.11 L64.28,33.50 " +
        "L64.84,33.94 L65.35,34.42 L65.80,34.94 L66.19,35.52 L66.54,36.14 L66.83,36.81 " +
        "L67.08,37.53 L67.28,38.25 L67.49,39.01 L67.70,39.79 L67.90,40.59 L68.11,41.41 " +
        "L68.31,42.24 L68.50,43.08 L68.69,43.93 L68.86,44.77 L69.03,45.60 L69.18,46.42 " +
        "L69.32,47.23 L69.44,48.01 L69.55,48.77 L69.63,49.50 L69.69,50.19 L69.73,50.85 " +
        "L69.74,51.46 L69.72,52.15 L69.66,52.86 L69.56,53.59 L69.43,54.32 L69.26,55.06 " +
        "L69.07,55.79 L68.84,56.51 L68.59,57.21 L68.32,57.89 L68.03,58.54 L67.72,59.16 " +
        "L67.39,59.73 L67.05,60.26 L66.71,60.74 L66.35,61.16 L65.99,61.51 L65.58,61.84 " +
        "L65.11,62.14 L64.59,62.42 L64.03,62.67 L63.42,62.90 L62.76,63.11 L62.06,63.30 " +
        "L61.31,63.46 L60.52,63.60 L59.70,63.73 L58.83,63.83 L57.93,63.91 L57.00,63.97 " +
        "L56.03,64.02 L55.03,64.04 L54.00,64.05 L52.97,64.04 L51.97,64.02 L51.00,63.97 " +
        "L50.07,63.91 L49.17,63.83 L48.30,63.73 L47.48,63.60 L46.69,63.46 L45.94,63.30 " +
        "L45.24,63.11 L44.58,62.90 L43.97,62.67 L43.41,62.42 L42.89,62.14 L42.42,61.84 " +
        "L42.01,61.51 L41.65,61.16 L41.29,60.74 L40.95,60.26 L40.61,59.73 L40.28,59.16 " +
        "L39.97,58.54 L39.68,57.89 L39.41,57.21 L39.16,56.51 L38.93,55.79 L38.74,55.06 " +
        "L38.57,54.32 L38.44,53.59 L38.34,52.86 L38.28,52.15 L38.26,51.46 L38.27,50.85 " +
        "L38.31,50.19 L38.37,49.50 L38.45,48.77 L38.56,48.01 L38.68,47.23 L38.82,46.42 " +
        "L38.97,45.60 L39.14,44.77 L39.31,43.93 L39.50,43.08 L39.69,42.24 L39.89,41.41 " +
        "L40.10,40.59 L40.30,39.79 L40.51,39.01 L40.72,38.25 L40.92,37.53 L41.17,36.81 " +
        "L41.46,36.14 L41.81,35.52 L42.20,34.94 L42.65,34.42 L43.16,33.94 L43.72,33.50 " +
        "L44.33,33.11 L45.01,32.76 L45.75,32.46 L46.54,32.19 L47.41,31.96 L48.33,31.77 " +
        "L49.33,31.62 L50.39,31.50 L51.52,31.42 L52.72,31.37 Z " +
        "M54.00,39.11 L54.99,39.10 L55.95,39.07 L56.87,39.03 L57.75,38.97 L58.59,38.89 " +
        "L59.39,38.80 L60.15,38.70 L60.86,38.58 L61.54,38.45 L62.18,38.31 L62.77,38.16 " +
        "L63.32,38.00 L63.83,37.83 L64.29,37.65 L64.55,37.59 L64.77,37.58 L64.97,37.63 " +
        "L65.13,37.73 L65.27,37.88 L65.39,38.08 L65.49,38.33 L65.56,38.62 L65.68,39.16 " +
        "L65.78,39.68 L65.88,40.19 L65.95,40.66 L66.00,41.12 L66.02,41.53 L65.99,41.91 " +
        "L65.93,42.25 L65.83,42.48 L65.69,42.70 L65.50,42.94 L65.27,43.18 L64.99,43.42 " +
        "L64.67,43.67 L64.30,43.92 L63.90,44.17 L63.45,44.42 L62.96,44.68 L62.43,44.92 " +
        "L61.89,45.14 L61.33,45.34 L60.76,45.52 L60.17,45.67 L59.56,45.80 L58.93,45.92 " +
        "L58.29,46.01 L57.63,46.09 L56.94,46.15 L56.24,46.20 L55.51,46.23 L54.77,46.24 " +
        "L54.00,46.25 L53.23,46.24 L52.49,46.23 L51.76,46.20 L51.06,46.15 L50.37,46.09 " +
        "L49.71,46.01 L49.07,45.92 L48.44,45.80 L47.83,45.67 L47.24,45.52 L46.67,45.34 " +
        "L46.11,45.14 L45.57,44.92 L45.04,44.68 L44.55,44.42 L44.10,44.17 L43.70,43.92 " +
        "L43.33,43.67 L43.01,43.42 L42.73,43.18 L42.50,42.94 L42.31,42.70 L42.17,42.48 " +
        "L42.07,42.25 L42.01,41.91 L41.98,41.53 L42.00,41.12 L42.05,40.66 L42.12,40.19 " +
        "L42.22,39.68 L42.32,39.16 L42.44,38.62 L42.51,38.33 L42.61,38.08 L42.73,37.88 " +
        "L42.87,37.73 L43.03,37.63 L43.23,37.58 L43.45,37.59 L43.71,37.65 L44.17,37.83 " +
        "L44.68,38.00 L45.23,38.16 L45.82,38.31 L46.46,38.45 L47.14,38.58 L47.85,38.70 " +
        "L48.61,38.80 L49.41,38.89 L50.25,38.97 L51.13,39.03 L52.05,39.07 L53.01,39.10 Z " +
        "M40.36,53.75 L40.34,53.55 L40.40,53.36 L40.53,53.20 L40.71,53.10 L40.91,53.07 " +
        "L41.10,53.12 L44.56,54.63 L44.63,54.66 L44.70,54.71 L44.75,54.76 L44.80,54.83 " +
        "L44.84,54.90 L44.87,54.97 L45.26,56.31 L45.28,56.51 L45.23,56.70 L45.11,56.86 " +
        "L44.93,56.97 L44.74,57.01 L44.54,56.97 L41.05,55.56 L40.98,55.52 L40.91,55.47 " +
        "L40.85,55.41 L40.80,55.34 L40.76,55.27 L40.73,55.19 Z " +
        "M67.27,55.19 L67.24,55.27 L67.20,55.34 L67.15,55.41 L67.09,55.47 L67.02,55.52 " +
        "L66.95,55.56 L63.46,56.97 L63.26,57.01 L63.07,56.97 L62.89,56.86 L62.77,56.70 " +
        "L62.72,56.51 L62.74,56.31 L63.13,54.97 L63.16,54.90 L63.20,54.83 L63.25,54.76 " +
        "L63.30,54.71 L63.37,54.66 L63.44,54.63 L66.90,53.12 L67.09,53.07 L67.29,53.10 " +
        "L67.47,53.20 L67.60,53.36 L67.66,53.55 L67.64,53.75 Z"

private const val LEFT_RAIL_PATH_DATA =
    "M43.10,63.69 L45.16,64.29 L37.29,76.64 L32.93,76.64 Z"
private const val RIGHT_RAIL_PATH_DATA =
    "M75.07,76.64 L70.71,76.64 L62.84,64.29 L64.90,63.69 Z"

private const val SLEEPER_BLUE_PATH_DATA =
    "M46.98,65.99 L61.02,65.99 L61.99,67.93 L46.01,67.93 Z"
private const val SLEEPER_ORANGE_PATH_DATA =
    "M44.92,69.86 L63.08,69.86 L64.17,72.04 L43.83,72.04 Z"
private const val SLEEPER_CRIMSON_PATH_DATA =
    "M42.74,74.10 L65.26,74.10 L66.47,76.64 L41.53,76.64 Z"

// Tight emblem crop box inside the 108x108 viewport so the sleek bullet train fills the composable crisply
private const val VIEWBOX_LEFT = 30.0f
private const val VIEWBOX_TOP = 30.0f
private const val VIEWBOX_SPAN = 48.0f

/**
 * Ultra-minimal pure OLED flat 2D vector Trensit bullet train emblem on a transparent canvas:
 * - Aerodynamic solid #FFFFFF high-speed train silhouette with negative-space wrap-around visor
 *   and sleek angular LED headlights
 * - Minimalist perspective white rails underneath
 * - Tri-color rail sleepers: LRT-1 Cobalt Blue (#3B82F6), LRT-2 Amber Orange (#F97316),
 *   and MRT-3 DOTr Crimson-Ruby (#F43F5E)
 */
@Composable
fun TrenSitLogo(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = "Trensit logo",
) {
    val cabCutoutPath = remember {
        PathParser().parsePathString(CAB_CUTOUT_PATH_DATA).toPath().apply {
            fillType = PathFillType.EvenOdd
        }
    }
    val leftRailPath = remember { PathParser().parsePathString(LEFT_RAIL_PATH_DATA).toPath() }
    val rightRailPath = remember { PathParser().parsePathString(RIGHT_RAIL_PATH_DATA).toPath() }
    val sleeperBluePath = remember { PathParser().parsePathString(SLEEPER_BLUE_PATH_DATA).toPath() }
    val sleeperOrangePath = remember { PathParser().parsePathString(SLEEPER_ORANGE_PATH_DATA).toPath() }
    val sleeperCrimsonPath = remember { PathParser().parsePathString(SLEEPER_CRIMSON_PATH_DATA).toPath() }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                if (contentDescriptionText != null) {
                    contentDescription = contentDescriptionText
                }
            },
    ) {
        val u = minOf(this.size.width, this.size.height)
        val ox = (this.size.width - u) / 2f
        val oy = (this.size.height - u) / 2f
        val scale = u / VIEWBOX_SPAN

        withTransform({
            translate(left = ox - VIEWBOX_LEFT * scale, top = oy - VIEWBOX_TOP * scale)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            // 1. Sleek aerodynamic bullet train silhouette with negative-space visor & headlights (#FFFFFF)
            drawPath(path = cabCutoutPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 2. Minimalist perspective rails (#FFFFFF)
            drawPath(path = leftRailPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = rightRailPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 3. Tri-color rail sleepers (LRT-1, LRT-2, MRT-3)
            drawPath(path = sleeperBluePath, color = Lrt1CobaltBlue, style = Fill)
            drawPath(path = sleeperOrangePath, color = Lrt2AmberOrange, style = Fill)
            drawPath(path = sleeperCrimsonPath, color = Mrt3CrimsonRuby, style = Fill)
        }
    }
}

/**
 * Backward-compatible alias delegating to [TrenSitLogo].
 */
@Composable
fun TrenCheckLogo(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = "Trensit logo",
) {
    TrenSitLogo(
        size = size,
        modifier = modifier,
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
