package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.trencheck.app.ui.theme.tactileClickable

private val FlatToggleTrackOnBlack = Color(0xFF121212)
private val FlatToggleTrackOnGlass = Color(0x73000000)
private val FlatToggleTrackBorder = Color(0xFF2A2A2A)
private val FlatToggleInactiveOnBlack = Color(0xFFA3A3A3)
private val FlatToggleInactiveOnGlass = Color(0xFFFFFFFF)
private val FlatToggleInset = 4.dp

@Immutable
data class SegmentedPillOption(
    val label: String,
    val leadingIcon: (@Composable () -> Unit)? = null,
)

/**
 * Standardized flat floating-capsule segmented toggle used across every 2-segment and 3-segment
 * switcher in TrenCheck:
 * - Outer track: flat CircleShape track (#121212 on #000000 screens, or flat 45% black 0x73000000
 *   when nested inside glass cards/sheets), plain 1.dp #2A2A2A solid border, and 4.dp uniform inset.
 * - Sliding thumb: flat solid #FFFFFF CircleShape pill gliding via [TrenCheckMotion.PillSlideSpring]
 *   with zero glass gradient or specular rim.
 * - Accessibility: wrapped in a 48.dp minimum touch-height target with [tactileClickable].
 */
@Composable
fun SegmentedPillToggle(
    options: List<SegmentedPillOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onGlassSurface: Boolean = false,
    compact: Boolean = false,
    height: Dp = if (compact) 40.dp else 46.dp,
) {
    if (options.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val fontSize = if (compact) 12.sp else 13.sp
    val touchHeight = maxOf(height, 48.dp)
    val trackFill = if (onGlassSurface) FlatToggleTrackOnGlass else FlatToggleTrackOnBlack
    val inactiveTextColor = if (onGlassSurface) FlatToggleInactiveOnGlass else FlatToggleInactiveOnBlack

    BoxWithConstraints(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        val count = options.size
        val trackInnerWidth = (maxWidth - FlatToggleInset * 2).coerceAtLeast(1.dp)
        val segmentWidth = trackInnerWidth / count
        val offsetX by animateDpAsState(
            targetValue = segmentWidth * clampedIndex,
            animationSpec = TrenCheckMotion.PillSlideSpring,
            label = "segmented_pill_thumb_offset",
        )

        // Flat outer track + 4.dp-inset solid white sliding pill thumb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(CircleShape)
                .background(trackFill)
                .border(1.dp, FlatToggleTrackBorder, CircleShape)
                .padding(FlatToggleInset),
        ) {
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureWhite),
            )
        }

        // Foreground option labels & optional icons across full >=48.dp touch target height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(touchHeight)
                .padding(horizontal = FlatToggleInset),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == clampedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) TrenCheckColors.PureBlack else inactiveTextColor,
                    animationSpec = tween(180),
                    label = "segmented_pill_text_color_$index",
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
private fun SegmentedPillTogglePreview() {
    TrenCheckTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SegmentedPillToggle(
                options = listOf(
                    SegmentedPillOption(label = "Beep Card"),
                    SegmentedPillOption(label = "SJT (No Card)"),
                ),
                selectedIndex = 0,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                onGlassSurface = true,
                height = 42.dp,
            )
            SegmentedPillToggle(
                options = listOf("LRT-1", "LRT-2", "MRT-3").map { code ->
                    SegmentedPillOption(
                        label = code,
                        leadingIcon = { TrainLineIcon(lineCode = code, size = 20.dp) },
                    )
                },
                selectedIndex = 1,
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp,
            )
            SegmentedPillToggle(
                options = listOf(
                    SegmentedPillOption(label = "List"),
                    SegmentedPillOption(label = "Map"),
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
