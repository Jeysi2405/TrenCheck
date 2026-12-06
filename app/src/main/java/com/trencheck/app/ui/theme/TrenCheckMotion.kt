package com.trencheck.app.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp

/**
 * Centralized TrenCheck motion physics and tactile haptic utilities.
 * All transitions stay snappy (150ms–280ms) so animations never block fast commuter actions.
 */
object TrenCheckMotion {
    /** Smooth spring for sliding white capsules inside segmented toggles & floating nav bar. */
    val PillSlideSpring = spring<Dp>(
        dampingRatio = 0.80f,
        stiffness = 460f,
    )

    /** Snappy spring for float progress bars & layout interpolation. */
    val ProgressSlideSpring = spring<Float>(
        dampingRatio = 0.80f,
        stiffness = 460f,
    )

    /** Crisp tactile spring for button press scale, icon pops, and 180° flips. */
    val TactileBounceSpring = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 520f,
    )

    /** Fast vertical slide + fade for station names and text state changes. */
    fun contentTransitionSpec(): ContentTransform {
        return (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 24 }) togetherWith
            fadeOut(tween(120))
    }

    /** Rolling digit transition for ₱ fare numerals and Beep card balances. */
    fun rollingAmountTransitionSpec(
        targetValue: Long,
        initialValue: Long,
    ): ContentTransform {
        val movingUp = targetValue >= initialValue
        return (
            slideInVertically(tween(200)) { height ->
                if (movingUp) height / 2 else -height / 2
            } + fadeIn(tween(180))
            ) togetherWith (
            slideOutVertically(tween(150)) { height ->
                if (movingUp) -height / 2 else height / 2
            } + fadeOut(tween(120))
            )
    }
}

/**
 * Combines press scale feedback (1.0f -> 0.96f releasing with TactileBounceSpring)
 * with subtle TextHandleMove haptic confirmation on click.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    role: Role? = null,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1.0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "tactile_press_scale",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
}
