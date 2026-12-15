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

// Exact flat 2D vector palette synced with ic_launcher_foreground.xml
private val SquircleSlate = Color(0xFF141821)
private val Lrt1CobaltBlue = Color(0xFF3B82F6)
private val Lrt2AmberOrange = Color(0xFFF97316)
private val Mrt3CrimsonRuby = Color(0xFFF43F5E)

// Exact 108x108 viewport vector path data synced with res/drawable/ic_launcher_foreground.xml
private const val CAB_PATH_DATA =
    "M40.92,40.08 L40.97,39.42 L41.09,38.80 L41.30,38.22 L41.59,37.68 L41.96,37.17 " +
        "L42.39,36.70 L42.89,36.26 L43.46,35.86 L44.09,35.49 L44.77,35.16 L45.51,34.86 " +
        "L46.30,34.59 L47.13,34.36 L48.01,34.16 L48.93,33.99 L49.89,33.85 L50.87,33.74 " +
        "L51.89,33.67 L52.93,33.62 L54.00,33.61 L55.07,33.62 L56.11,33.67 L57.13,33.74 " +
        "L58.11,33.85 L59.07,33.99 L59.99,34.16 L60.87,34.36 L61.70,34.59 L62.49,34.86 " +
        "L63.23,35.16 L63.91,35.49 L64.54,35.86 L65.11,36.26 L65.61,36.70 L66.04,37.17 " +
        "L66.41,37.68 L66.70,38.22 L66.91,38.80 L67.03,39.42 L67.08,40.08 L67.08,57.38 " +
        "L67.05,58.18 L66.97,58.91 L66.83,59.58 L66.64,60.17 L66.39,60.71 L66.10,61.18 " +
        "L65.75,61.59 L65.36,61.95 L64.91,62.25 L64.41,62.50 L63.87,62.71 L63.28,62.87 " +
        "L62.65,62.99 L61.96,63.08 L61.24,63.13 L60.47,63.14 L47.53,63.14 L46.76,63.13 " +
        "L46.04,63.08 L45.35,62.99 L44.72,62.87 L44.13,62.71 L43.59,62.50 L43.09,62.25 " +
        "L42.64,61.95 L42.25,61.59 L41.90,61.18 L41.61,60.71 L41.36,60.17 L41.17,59.58 " +
        "L41.03,58.91 L40.95,58.18 L40.92,57.38 Z"

private const val WINDSHIELD_PATH_DATA =
    "M49.92,36.70 L58.08,36.70 L60.61,40.64 L63.56,40.64 L63.98,40.69 L64.29,40.81 " +
        "L64.51,41.02 L64.65,41.29 L64.73,41.62 L64.75,42.01 L64.73,42.43 L64.69,42.89 " +
        "L63.84,50.06 L63.71,50.50 L63.53,50.86 L63.30,51.17 L63.02,51.42 L62.69,51.62 " +
        "L62.32,51.78 L61.91,51.92 L61.45,52.03 L54.84,53.44 L54.48,53.53 L54.22,53.58 " +
        "L54.00,53.60 L53.78,53.58 L53.52,53.53 L53.16,53.44 L46.55,52.03 L46.09,51.92 " +
        "L45.68,51.78 L45.31,51.62 L44.98,51.42 L44.70,51.17 L44.47,50.86 L44.29,50.50 " +
        "L44.16,50.06 L43.31,42.89 L43.27,42.43 L43.25,42.01 L43.27,41.62 L43.35,41.29 " +
        "L43.49,41.02 L43.71,40.81 L44.02,40.69 L44.44,40.64 L47.39,40.64 Z"

private const val DEST_BAR_PATH_DATA =
    "M49.92,38.67 L58.08,38.67 L59.20,40.64 L55.55,40.64 L54.00,42.19 L52.45,40.64 L48.80,40.64 Z"
private const val T_LEFT_PATH_DATA =
    "M49.22,42.33 L52.45,42.33 L53.58,43.45 L53.58,49.22 L52.31,47.95 L52.31,44.16 L50.48,44.16 Z"
private const val T_RIGHT_PATH_DATA =
    "M57.52,44.16 L55.69,44.16 L55.69,47.95 L54.42,49.22 L54.42,43.45 L55.55,42.33 L58.78,42.33 Z"

private const val HL_LEFT_OUTER_PATH_DATA =
    "M43.31,54.84 L46.83,55.55 L48.09,56.81 L49.08,59.20 L45.70,58.64 L44.16,57.38 Z"
private const val HL_LEFT_INNER_PATH_DATA =
    "M44.58,55.97 L46.69,56.39 L47.53,57.23 L47.81,57.94 L45.84,57.66 L45.00,56.81 Z"
private const val HL_RIGHT_OUTER_PATH_DATA =
    "M63.84,57.38 L62.30,58.64 L58.92,59.20 L59.91,56.81 L61.17,55.55 L64.69,54.84 Z"
private const val HL_RIGHT_INNER_PATH_DATA =
    "M63.00,56.81 L62.16,57.66 L60.19,57.94 L60.47,57.23 L61.31,56.39 L63.42,55.97 Z"

private const val LEFT_RAIL_PATH_DATA =
    "M45.42,64.55 L47.25,64.55 L40.22,74.53 L36.56,74.53 Z"
private const val RIGHT_RAIL_PATH_DATA =
    "M71.44,74.53 L67.78,74.53 L60.75,64.55 L62.58,64.55 Z"

private const val SLEEPER_BLUE_PATH_DATA =
    "M47.81,65.53 L60.19,65.53 L61.03,66.94 L46.97,66.94 Z"
private const val SLEEPER_ORANGE_PATH_DATA =
    "M45.84,68.34 L62.16,68.34 L63.14,70.03 L44.86,70.03 Z"
private const val SLEEPER_CRIMSON_PATH_DATA =
    "M43.59,71.58 L64.41,71.58 L65.53,73.55 L42.47,73.55 Z"

// Tight emblem crop box inside the 108x108 viewport so the train + rails fill the composable crisply
private const val VIEWBOX_LEFT = 32.0f
private const val VIEWBOX_TOP = 32.0f
private const val VIEWBOX_SPAN = 44.0f

/**
 * Pure flat 2D geometric vector Trensit front-facing metro train emblem on a transparent canvas:
 * - Aerodynamic solid #FFFFFF metro train cab
 * - Recessed #141821 panoramic windshield featuring the geometric split-'T' emblem
 * - Sculpted headlights and minimalist perspective white rails underneath
 * - Tri-color rail sleepers: LRT-1 Cobalt Blue (#3B82F6), LRT-2 Amber Orange (#F97316),
 *   and MRT-3 DOTr Crimson-Ruby (#F43F5E)
 */
@Composable
fun TrenSitLogo(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = "Trensit logo",
) {
    val cabPath = remember { PathParser().parsePathString(CAB_PATH_DATA).toPath() }
    val windshieldPath = remember { PathParser().parsePathString(WINDSHIELD_PATH_DATA).toPath() }
    val destBarPath = remember { PathParser().parsePathString(DEST_BAR_PATH_DATA).toPath() }
    val tLeftPath = remember { PathParser().parsePathString(T_LEFT_PATH_DATA).toPath() }
    val tRightPath = remember { PathParser().parsePathString(T_RIGHT_PATH_DATA).toPath() }
    val hlLeftOuterPath = remember { PathParser().parsePathString(HL_LEFT_OUTER_PATH_DATA).toPath() }
    val hlLeftInnerPath = remember { PathParser().parsePathString(HL_LEFT_INNER_PATH_DATA).toPath() }
    val hlRightOuterPath = remember { PathParser().parsePathString(HL_RIGHT_OUTER_PATH_DATA).toPath() }
    val hlRightInnerPath = remember { PathParser().parsePathString(HL_RIGHT_INNER_PATH_DATA).toPath() }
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
            // 1. Outer aerodynamic metro train cab (#FFFFFF)
            drawPath(path = cabPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 2. Recessed dark panoramic windshield & brow (#141821)
            drawPath(path = windshieldPath, color = SquircleSlate, style = Fill)

            // 3. Destination bar & geometric split-'T' emblem (#FFFFFF)
            drawPath(path = destBarPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = tLeftPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = tRightPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 4. Sculpted headlights
            drawPath(path = hlLeftOuterPath, color = SquircleSlate, style = Fill)
            drawPath(path = hlLeftInnerPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = hlRightOuterPath, color = SquircleSlate, style = Fill)
            drawPath(path = hlRightInnerPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 5. Minimalist perspective rails (#FFFFFF)
            drawPath(path = leftRailPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = rightRailPath, color = TrenCheckColors.PureWhite, style = Fill)

            // 6. Tri-color rail sleepers (LRT-1, LRT-2, MRT-3)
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
