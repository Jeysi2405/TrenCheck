package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.TrenCheckTheme
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.frostedWhiteGlass
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable

private val GlassToggleTrackTop = Color(0xD914161C)
private val GlassToggleTrackBottom = Color(0xEB0A0B0E)
private val GlassToggleTrackInset = 4.dp

@Immutable
data class GlassToggleOption(
    val label: String,
    val leadingIcon: (@Composable () -> Unit)? = null,
)

/**
 * Unified floating-capsule glassmorphic segmented toggle used across every 2-segment and 3-segment
 * switcher in TrenCheck:
 * - Outer track: CircleShape smoked dark glass (0xD914161C -> 0xEB0A0B0E) with top-left light
 *   refraction, 1.25.dp beveled specular rim, and uniform 4.dp inset padding.
 * - Sliding thumb: 4.dp-inset luminous frosted-white CircleShape capsule gliding via
 *   [TrenCheckMotion.PillSlideSpring].
 * - Accessibility: wrapped in a 48.dp minimum touch-height target for Fitts's Law comfort, with
 *   [tactileClickable] press scale + TextHandleMove haptic confirmation.
 */
@Composable
fun GlassSegmentedToggle(
    options: List<GlassToggleOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    height: Dp = if (compact) 40.dp else 46.dp,
) {
    if (options.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val fontSize = if (compact) 12.sp else 13.sp
    val touchHeight = maxOf(height, 48.dp)

    BoxWithConstraints(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        val count = options.size
        val trackInnerWidth = (maxWidth - GlassToggleTrackInset * 2).coerceAtLeast(1.dp)
        val segmentWidth = trackInnerWidth / count
        val offsetX by animateDpAsState(
            targetValue = segmentWidth * clampedIndex,
            animationSpec = TrenCheckMotion.PillSlideSpring,
            label = "glass_toggle_thumb_offset",
        )

        // Smoked dark glass outer track + 4.dp-inset floating frosted-white sliding capsule
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .smokedDarkGlass(
                    shape = CircleShape,
                    topColor = GlassToggleTrackTop,
                    bottomColor = GlassToggleTrackBottom,
                    borderWidth = 1.25.dp,
                )
                .padding(GlassToggleTrackInset),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .frostedWhiteGlass(shape = CircleShape),
            )
        }

        // Foreground option labels & optional icons across full >=48.dp touch target height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(touchHeight)
                .padding(horizontal = GlassToggleTrackInset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == clampedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) TrenCheckColors.PureBlack else TrenCheckColors.PureWhite,
                    animationSpec = tween(180),
                    label = "glass_toggle_text_color_$index",
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { this.selected = isSelected }
                        .clip(CircleShape)
                        .tactileClickable(role = Role.Tab, pressedScale = 0.97f) {
                            onSelect(index)
                        }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                ) {
                    option.leadingIcon?.invoke()
                    Text(
                        text = option.label,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = fontSize,
                        letterSpacing = 0.1.sp,
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun GlassSegmentedTogglePreview() {
    TrenCheckTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassSegmentedToggle(
                options = listOf(
                    GlassToggleOption(label = "Beep Card"),
                    GlassToggleOption(label = "SJT (No Card)"),
                ),
                selectedIndex = 0,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                height = 42.dp,
            )
            GlassSegmentedToggle(
                options = listOf("LRT-1", "LRT-2", "MRT-3").map { code ->
                    GlassToggleOption(
                        label = code,
                        leadingIcon = { TrainLineIcon(lineCode = code, size = 20.dp) },
                    )
                },
                selectedIndex = 1,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp,
            )
            GlassSegmentedToggle(
                options = listOf(
                    GlassToggleOption(label = "List"),
                    GlassToggleOption(label = "Map"),
                ),
                selectedIndex = 0,
                onSelect = {},
                modifier = Modifier.width(128.dp),
                compact = true,
                height = 40.dp,
            )
        }
    }
}
