package com.trencheck.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.TransferWithinAStation
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TutorialScrimColor = Color(0xCC000000)
private val TutorialCardShape = RoundedCornerShape(24.dp)
private val TutorialPreviewBoxShape = RoundedCornerShape(16.dp)
private val TutorialPreviewBg = Color(0x80090A0D)
private val TutorialFlatButtonFill = Color(0xFF1A1A1A)
private val TutorialFlatButtonBorder = Color(0xFF2E2E2E)
private val TutorialDisabledFill = Color(0xFF161616)
private val TutorialDisabledBorder = Color(0xFF2A2A2A)
private val TutorialDisabledLabelColor = Color(0xFF666666)
private val TutorialProgressTrackColor = Color(0x24FFFFFF)

private data class TutorialStepSpec(
    val title: String,
    val body: String,
)

private val TUTORIAL_STEPS = listOf(
    TutorialStepSpec(
        title = "Train Line Pills",
        body = "Select your starting rail line first. The glass card color and station list adapt to that train line.",
    ),
    TutorialStepSpec(
        title = "FROM, TO & Swap (⇅)",
        body = "Tap FROM or TO to pick stations—even on another rail line for automatic transfer guides—or tap ⇅ to reverse your route.",
    ),
    TutorialStepSpec(
        title = "Beep Card | SJT & Discount",
        body = "Switch between Beep card balance deduction and Single Journey Ticket mode, or toggle your 50% Student, Senior, or PWD discount.",
    ),
    TutorialStepSpec(
        title = "Exit Gate, Stop Alert & Log Trip",
        body = "Check street-side exit landmarks, start a vibration alert 1 station before arrival, or log your trip and deduct fare.",
    ),
    TutorialStepSpec(
        title = "History Button (Top Right)",
        body = "Open Trip History to review logged trips, check paid fares, or tap any past trip to reload that route.",
    ),
    TutorialStepSpec(
        title = "Bottom Navigation",
        body = "Switch between live trip planning, full offline fare matrices and maps, street-side gate guides, and Beep card settings.",
    ),
)

/**
 * 6-step interactive glassmorphic walkthrough overlay with a mandatory 3-second reading
 * countdown timer per step.
 */
@Composable
fun AppTutorialOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var currentStep by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(3) }
    val timerProgress = remember { Animatable(0f) }

    val totalSteps = TUTORIAL_STEPS.size
    val isLastStep = currentStep == totalSteps - 1
    val canAdvance = remainingSeconds == 0

    // Mandatory 3-second (3000ms) reading timer on every step change
    LaunchedEffect(currentStep) {
        remainingSeconds = 3
        timerProgress.snapTo(0f)
        val progressJob = launch {
            timerProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 3000, easing = LinearEasing),
            )
        }
        for (sec in 2 downTo 0) {
            delay(1000L)
            remainingSeconds = sec
        }
        progressJob.join()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed && canAdvance) 0.96f else 1.0f,
        animationSpec = TrenCheckMotion.TactileBounceSpring,
        label = "tutorial_next_scale",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TutorialScrimColor)
            // Intercept taps so background controls cannot be accidentally pressed during walkthrough
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedDarkGlass(shape = TutorialCardShape)
                .padding(20.dp),
        ) {
            // Top Row: Step counter badge + 6-segment indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TutorialFlatButtonFill)
                        .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                        .padding(horizontal = 11.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${currentStep + 1} / $totalSteps",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(totalSteps) { index ->
                        val isCurrent = index == currentStep
                        val isDone = index < currentStep
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (isCurrent) 20.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> TrenCheckColors.PureWhite
                                        isDone -> Color(0x80FFFFFF)
                                        else -> TutorialProgressTrackColor
                                    },
                                ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated visual button/icon preview + title + explanation copy
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                },
                label = "tutorial_step_content",
            ) { stepIndex ->
                val spec = TUTORIAL_STEPS[stepIndex]
                Column(modifier = Modifier.fillMaxWidth()) {
                    TutorialVisualPreview(stepIndex = stepIndex)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = spec.title,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        color = TrenCheckColors.PureWhite,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = spec.body,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = RailGlassColors.SecondaryText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Smooth 3-second reading timer progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(TutorialProgressTrackColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(timerProgress.value.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(TrenCheckColors.PureWhite),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Action Row: Previous (Steps 2-6, instant) + Next/Finish (3s countdown gated)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentStep > 0) {
                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                            .tactileClickable(role = Role.Button) {
                                currentStep = (currentStep - 1).coerceAtLeast(0)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Previous",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                        )
                    }
                }

                val primaryLabel = when {
                    !canAdvance && isLastStep -> "Finish (${remainingSeconds}s)"
                    !canAdvance -> "Next (${remainingSeconds}s)"
                    isLastStep -> "Finish"
                    else -> "Next →"
                }

                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .graphicsLayer {
                            scaleX = nextScale
                            scaleY = nextScale
                        }
                        .then(
                            if (canAdvance) {
                                Modifier
                                    .clip(CircleShape)
                                    .background(TrenCheckColors.PureWhite)
                            } else {
                                Modifier
                                    .clip(CircleShape)
                                    .background(TutorialDisabledFill)
                                    .border(1.dp, TutorialDisabledBorder, CircleShape)
                            },
                        )
                        .clickable(
                            enabled = canAdvance,
                            interactionSource = nextInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isLastStep) {
                                    onFinished()
                                } else {
                                    currentStep++
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = primaryLabel,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = if (canAdvance) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 14.sp,
                        letterSpacing = 0.2.sp,
                        color = if (canAdvance) TrenCheckColors.PureBlack else TutorialDisabledLabelColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialVisualPreview(stepIndex: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(TutorialPreviewBoxShape)
            .background(TutorialPreviewBg)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (stepIndex) {
            0 -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        TrainLineIcon(lineCode = "LRT-1", size = 16.dp)
                        Text(
                            text = "LRT-1",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TrenCheckColors.PureBlack,
                        )
                    }
                    listOf("LRT-2", "MRT-3").forEach { code ->
                        Row(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(CircleShape)
                                .background(TutorialFlatButtonFill)
                                .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            TrainLineIcon(lineCode = code, size = 16.dp)
                            Text(
                                text = code,
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = RailGlassColors.SecondaryText,
                            )
                        }
                    }
                }
            }

            1 -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "FROM · Pedro Gil",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Text(
                            text = "TO · North Avenue",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = RailGlassColors.SecondaryText,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = null,
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            2 -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                            .padding(horizontal = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Beep Card",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureBlack,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                            .padding(horizontal = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "SJT",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = RailGlassColors.SecondaryText,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "50% DISC ⇄",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                }
            }

            3 -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Exit Gate",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape)
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Alert",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Log Trip",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureBlack,
                        )
                    }
                }
            }

            4 -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(TutorialFlatButtonFill)
                            .border(1.dp, TutorialFlatButtonBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Trip History",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Text(
                            text = "Tap any logged route to reload",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = RailGlassColors.SecondaryText,
                        )
                    }
                }
            }

            else -> {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .smokedDarkGlass(shape = CircleShape)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsTransit,
                            contentDescription = null,
                            tint = TrenCheckColors.PureBlack,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Ride",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = TrenCheckColors.PureBlack,
                        )
                    }
                    listOf(
                        Icons.Outlined.Map to "Fares",
                        Icons.Outlined.TransferWithinAStation to "Gates",
                        Icons.Outlined.CreditCard to "Cards",
                    ).forEach { (icon, label) ->
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = RailGlassColors.MicroLabelText,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = label,
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = RailGlassColors.MicroLabelText,
                            )
                        }
                    }
                }
            }
        }
    }
}
