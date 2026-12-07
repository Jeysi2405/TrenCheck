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
private val VisorFasciaBlack = Color(0xFF05070A)
private val WindshieldSlateNavy = Color(0xFF162032)
private val CouplerDarkGray = Color(0xFF2E2E2E)
private val Lrt1CobaltBlue = Color(0xFF3B82F6)
private val Lrt2AmberOrange = Color(0xFFF97316)
private val Mrt3CrimsonRuby = Color(0xFFF43F5E)

// Exact 108x108 viewport vector path data synced with res/drawable/ic_launcher_foreground.xml
private const val CAB_PATH_DATA =
    "M35.40,34.86 A9.50,9.50 0 0 1 44.88,26.00 L63.12,26.00 A9.50,9.50 0 0 1 72.60,34.86 " +
        "L74.35,60.98 A6.20,6.20 0 0 1 68.17,67.60 L39.83,67.60 A6.20,6.20 0 0 1 33.65,60.98 Z"
private const val VISOR_PATH_DATA =
    "M38.98,36.25 A6.20,6.20 0 0 1 45.17,30.50 L62.83,30.50 A6.20,6.20 0 0 1 69.02,36.25 " +
        "L70.42,55.54 A3.60,3.60 0 0 1 66.83,59.40 L41.17,59.40 A3.60,3.60 0 0 1 37.58,55.54 Z"
private const val WINDSHIELD_PATH_DATA =
    "M38.98,36.25 A6.20,6.20 0 0 1 45.17,30.50 L62.83,30.50 A6.20,6.20 0 0 1 69.02,36.25 " +
        "L69.89,48.30 L38.11,48.30 Z"
private const val COUPLER_PATH_DATA =
    "M48.80,62.20 L59.20,62.20 A1.30,1.30 0 0 1 60.50,63.50 L60.50,63.50 " +
        "A1.30,1.30 0 0 1 59.20,64.80 L48.80,64.80 A1.30,1.30 0 0 1 47.50,63.50 " +
        "L47.50,63.50 A1.30,1.30 0 0 1 48.80,62.20 Z"
private const val LEFT_RAIL_PATH_DATA =
    "M42.40,70.00 L45.40,70.00 L40.20,81.80 L36.80,81.80 Z"
private const val RIGHT_RAIL_PATH_DATA =
    "M62.60,70.00 L65.60,70.00 L71.20,81.80 L67.80,81.80 Z"
private const val SLEEPER_TOP_PATH_DATA =
    "M39.20,72.80 L68.80,72.80 A0.80,0.80 0 0 1 69.60,73.60 L69.60,74.20 " +
        "A0.80,0.80 0 0 1 68.80,75.00 L39.20,75.00 A0.80,0.80 0 0 1 38.40,74.20 " +
        "L38.40,73.60 A0.80,0.80 0 0 1 39.20,72.80 Z"
private const val SLEEPER_BOTTOM_PATH_DATA =
    "M36.60,77.50 L71.40,77.50 A0.80,0.80 0 0 1 72.20,78.30 L72.20,79.10 " +
        "A0.80,0.80 0 0 1 71.40,79.90 L36.60,79.90 A0.80,0.80 0 0 1 35.80,79.10 " +
        "L35.80,78.30 A0.80,0.80 0 0 1 36.60,77.50 Z"

// Tight emblem crop box inside the 108x108 viewport so the train fills the composable crisply
private const val VIEWBOX_LEFT = 24.0f
private const val VIEWBOX_TOP = 23.9f
private const val VIEWBOX_SPAN = 60.0f

private const val HEADLIGHT_CY = 53.85f
private const val HEADLIGHT_RADIUS = 2.85f

/**
 * Pure flat 2D geometric vector modern front-facing train emblem on a transparent canvas:
 * - Aerodynamic solid #FFFFFF metro train cab
 * - Unified dark recessed front visor: #162032 panoramic windshield + #05070A headlight fascia
 * - Three flat tri-color headlight dots: LRT-1 Cobalt Blue (#3B82F6), LRT-2 Amber Orange (#F97316),
 *   and MRT-3 DOTr Crimson-Ruby (#F43F5E)
 * - Clean #2E2E2E center coupler slot and minimalist perspective white rail tracks underneath
 */
@Composable
fun TrenSitLogo(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = "Trensit logo",
) {
    val cabPath = remember { PathParser().parsePathString(CAB_PATH_DATA).toPath() }
    val visorPath = remember { PathParser().parsePathString(VISOR_PATH_DATA).toPath() }
    val windshieldPath = remember { PathParser().parsePathString(WINDSHIELD_PATH_DATA).toPath() }
    val couplerPath = remember { PathParser().parsePathString(COUPLER_PATH_DATA).toPath() }
    val leftRailPath = remember { PathParser().parsePathString(LEFT_RAIL_PATH_DATA).toPath() }
    val rightRailPath = remember { PathParser().parsePathString(RIGHT_RAIL_PATH_DATA).toPath() }
    val sleeperTopPath = remember { PathParser().parsePathString(SLEEPER_TOP_PATH_DATA).toPath() }
    val sleeperBottomPath = remember { PathParser().parsePathString(SLEEPER_BOTTOM_PATH_DATA).toPath() }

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

            // 2. Unified dark recessed visor & lower headlight fascia (#05070A)
            drawPath(path = visorPath, color = VisorFasciaBlack, style = Fill)

            // 3. Upper panoramic windshield (#162032, completely flat)
            drawPath(path = windshieldPath, color = WindshieldSlateNavy, style = Fill)

            // 4. Three flat tri-color headlight dots (LRT-1, LRT-2, MRT-3)
            drawCircle(
                color = Lrt1CobaltBlue,
                radius = HEADLIGHT_RADIUS,
                center = Offset(44.0f, HEADLIGHT_CY),
            )
            drawCircle(
                color = Lrt2AmberOrange,
                radius = HEADLIGHT_RADIUS,
                center = Offset(54.0f, HEADLIGHT_CY),
            )
            drawCircle(
                color = Mrt3CrimsonRuby,
                radius = HEADLIGHT_RADIUS,
                center = Offset(64.0f, HEADLIGHT_CY),
            )

            // 5. Lower bumper center coupler slot (#2E2E2E)
            drawPath(path = couplerPath, color = CouplerDarkGray, style = Fill)

            // 6. Minimalist perspective rail tracks & sleepers (#FFFFFF)
            drawPath(path = leftRailPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = rightRailPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = sleeperTopPath, color = TrenCheckColors.PureWhite, style = Fill)
            drawPath(path = sleeperBottomPath, color = TrenCheckColors.PureWhite, style = Fill)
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
