package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.frostedWhiteGlass
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable

val TrenCheckCardShape = RoundedCornerShape(12.dp)
val TrenCheckButtonShape = RoundedCornerShape(10.dp)
val TrenCheckChipShape = RoundedCornerShape(8.dp)
val TrenCheckBottomSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

data class SlidingSegmentOption(
    val label: String,
    val leadingIcon: (@Composable () -> Unit)? = null,
)

/**
 * Reusable pill-rounded segmented control with a smoothly gliding #FFFFFF CircleShape thumb
 * driven by TrenCheckMotion.PillSlideSpring, animated label color crossfades, and haptic clicks.
 */
@Composable
fun SlidingPillSegmentedControl(
    options: List<SlidingSegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    trackColor: Color = TrenCheckColors.PureBlack,
    trackBorderColor: Color = TrenCheckColors.HairlineBorder,
    selectedTextColor: Color = TrenCheckColors.PureBlack,
    unselectedTextColor: Color = TrenCheckColors.SecondaryText,
    unselectedFontWeight: FontWeight = FontWeight.SemiBold,
    useSmokedDarkGlassTrack: Boolean = false,
    useFrostedWhiteThumb: Boolean = false,
    cellSpacing: Dp = 6.dp,
    fontSizeSp: Int = 12,
) {
    if (options.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, options.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .height(height)
            .then(
                if (useSmokedDarkGlassTrack) {
                    Modifier.smokedDarkGlass(shape = CircleShape)
                } else {
                    Modifier
                        .clip(CircleShape)
                        .background(trackColor)
                        .border(1.dp, trackBorderColor, CircleShape)
                },
            )
            .padding(if (height <= 40.dp) 3.dp else 4.dp),
    ) {
        val count = options.size
        val totalGap = cellSpacing * (count - 1)
        val slotWidth = ((maxWidth - totalGap) / count).coerceAtLeast(1.dp)
        val indicatorOffset by animateDpAsState(
            targetValue = (slotWidth + cellSpacing) * clampedIndex,
            animationSpec = TrenCheckMotion.PillSlideSpring,
            label = "sliding_pill_offset",
        )

        // Sliding white capsule thumb (frosted crystal glass when enabled, flat monochrome by default)
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(slotWidth)
                .fillMaxHeight()
                .then(
                    if (useFrostedWhiteThumb) {
                        Modifier.frostedWhiteGlass(shape = CircleShape, borderWidth = 1.dp)
                    } else {
                        Modifier
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                    },
                ),
        )

        // Foreground clickable segment labels
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(cellSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == clampedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    animationSpec = tween(180),
                    label = "segment_text_color_$index",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { this.selected = isSelected }
                        .clip(CircleShape)
                        .tactileClickable(role = Role.Tab, pressedScale = 0.97f) {
                            onSelect(index)
                        }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        option.leadingIcon?.invoke()
                        Text(
                            text = option.label,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else unselectedFontWeight,
                            fontSize = fontSizeSp.sp,
                            letterSpacing = 0.2.sp,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonochromeSheetDragHandle(
    modifier: Modifier = Modifier,
    handleColor: Color = TrenCheckColors.HairlineBorder,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(handleColor),
        )
    }
}

/**
 * Standardized circular 36.dp close (×) button (#1A1A1A fill, 1.dp #2E2E2E border)
 * wrapped in a 48.dp × 48.dp tactile touch target for all TrenCheck modal sheets.
 */
@Composable
fun MonochromeSheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Close",
    containerColor: Color = TrenCheckColors.SelectedCardSurface,
    borderColor: Color = TrenCheckColors.HairlineBorder,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .tactileClickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = contentDescription,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun MonochromePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1.0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "primary_btn_scale",
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = TrenCheckColors.PureWhite,
            contentColor = TrenCheckColors.PureBlack,
            disabledContainerColor = TrenCheckColors.HairlineBorder,
            disabledContentColor = TrenCheckColors.SecondaryText,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        Text(
            text = text,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp,
        )
    }
}

@Composable
fun MonochromeOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1.0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "outlined_btn_scale",
    )

    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = CircleShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) TrenCheckColors.HairlineBorder else TrenCheckColors.DisabledContent,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TrenCheckColors.CardSurface,
            contentColor = TrenCheckColors.PureWhite,
            disabledContainerColor = TrenCheckColors.PureBlack,
            disabledContentColor = TrenCheckColors.DisabledContent,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) {
        Text(
            text = text,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp,
        )
    }
}

@Composable
fun MonochromeOptionCard(
    title: String,
    subtitle: String,
    badge: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(180),
        label = "option_card_border",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface,
        animationSpec = tween(180),
        label = "option_card_bg",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        animationSpec = tween(180),
        label = "option_card_title",
    )
    val subtitleColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.HairlineBorder else TrenCheckColors.InactiveNavContent,
        animationSpec = tween(180),
        label = "option_card_subtitle",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(TrenCheckCardShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = TrenCheckCardShape)
            .semantics { this.selected = selected }
            .tactileClickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )
                MonochromeTag(text = badge, inverted = false, onLightSurface = selected)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor,
            )
        }

        if (selected) {
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = TrenCheckColors.PureBlack,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun MonochromeCheckIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack,
        animationSpec = tween(160),
        label = "check_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(160),
        label = "check_border",
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(4.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = TrenCheckColors.PureBlack,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
fun MonochromeTag(
    text: String,
    inverted: Boolean = false,
    onLightSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        onLightSurface -> TrenCheckColors.PureBlack
        inverted -> TrenCheckColors.PureWhite
        else -> TrenCheckColors.PureBlack
    }
    val borderColor = when {
        onLightSurface -> TrenCheckColors.PureBlack
        inverted -> TrenCheckColors.PureWhite
        else -> TrenCheckColors.HairlineBorder
    }
    val textColor = when {
        onLightSurface -> TrenCheckColors.PureWhite
        inverted -> TrenCheckColors.PureBlack
        else -> TrenCheckColors.SecondaryText
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(4.dp),
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}

@Composable
fun MonochromeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface,
        animationSpec = tween(180),
        label = "chip_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(180),
        label = "chip_border",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        animationSpec = tween(180),
        label = "chip_content",
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = CircleShape,
            )
            .semantics { this.selected = selected }
            .tactileClickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = if (leadingIcon != null) 10.dp else 14.dp,
                vertical = 10.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun OnboardingStepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
) {
    val targetFraction = (currentStep.toFloat() / totalSteps.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = TrenCheckMotion.ProgressSlideSpring,
        label = "onboarding_step_progress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(TrenCheckColors.HairlineBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(TrenCheckColors.PureWhite),
        )
    }
}
