package com.trencheck.app.ui.ride

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.ui.components.MonochromeSheetCloseButton
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable
import java.util.Locale

private val SyncSheetInputFill = Color(0xFF0A0A0A)
private val SyncSheetQuickPillFill = Color(0xFF161616)
private val QUICK_RELOAD_AMOUNTS_PESOS = listOf(50, 100, 200, 500)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncBalanceSheet(
    card: BeepCardEntity,
    onSaveBalance: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val originalFormatted = remember(card.id, card.balanceCentavos) {
        String.format(Locale.US, "%.2f", card.balancePesos)
    }

    var balanceText by remember(card.id, card.balanceCentavos) {
        mutableStateOf(originalFormatted)
    }
    var isInputFocused by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedCentavos = remember(balanceText) { parsePesoInputToCentavos(balanceText) }
    val subtitleText = if (parsedCentavos != null && parsedCentavos != card.balanceCentavos) {
        "${card.label} · ${card.formattedBalance()} → ${BeepCardEntity.formatPesoFromCentavos(parsedCentavos)}"
    } else {
        "${card.label} · Current: ${card.formattedBalance()}"
    }

    fun submitBalance() {
        val centavos = parsePesoInputToCentavos(balanceText)
        if (centavos == null) {
            errorText = "Enter an amount from ₱0.00 to ₱10,000.00."
        } else {
            onSaveBalance(centavos)
            onDismiss()
        }
    }

    val inputBorderColor by animateColorAsState(
        targetValue = if (isInputFocused) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
        animationSpec = tween(160),
        label = "sync_input_border_color",
    )
    val inputBorderWidth by animateDpAsState(
        targetValue = if (isInputFocused) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "sync_input_border_width",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            // Standardized Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sync / Reload Balance",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    AnimatedContent(
                        targetState = subtitleText,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                        label = "sync_subtitle_preview",
                    ) { text ->
                        Text(
                            text = text,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TrenCheckColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                MonochromeSheetCloseButton(onClick = onDismiss)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Reload Row: 4 equal-width CircleShape pills incrementing input amount smoothly
            Text(
                text = "QUICK RELOAD",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QUICK_RELOAD_AMOUNTS_PESOS.forEach { pesos ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(SyncSheetQuickPillFill)
                            .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                            .tactileClickable(role = Role.Button) {
                                val current = parsePesoInputToCentavos(balanceText) ?: 0L
                                val next = (current + pesos * 100L)
                                    .coerceIn(0L, BeepCardEntity.MAX_BALANCE_CENTAVOS)
                                balanceText = String.format(Locale.US, "%.2f", next / 100.0)
                                errorText = null
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "+₱$pesos",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Set Exact Turnstile Balance Pill Input
            Text(
                text = "SET EXACT TURNSTILE BALANCE",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(SyncSheetInputFill)
                    .border(inputBorderWidth, inputBorderColor, CircleShape)
                    .padding(start = 18.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "₱",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TrenCheckColors.PureWhite,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (balanceText.isEmpty()) {
                        Text(
                            text = "0.00",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TrenCheckColors.InactiveNavContent,
                        )
                    }
                    BasicTextField(
                        value = balanceText,
                        onValueChange = { raw ->
                            balanceText = filterPesoText(raw)
                            errorText = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TrenCheckColors.PureWhite,
                        ),
                        cursorBrush = SolidColor(TrenCheckColors.PureWhite),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitBalance() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isInputFocused = it.isFocused },
                    )
                }

                // Quick clear / reset icon
                val showReset = balanceText.isEmpty()
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .tactileClickable(role = Role.Button) {
                            balanceText = if (showReset) originalFormatted else ""
                            errorText = null
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = TrenCheckColors.SelectedCardSurface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showReset) Icons.Rounded.Replay else Icons.Rounded.Close,
                                contentDescription = if (showReset) "Reset balance" else "Clear amount",
                                tint = TrenCheckColors.SecondaryText,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "! $errorText",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Save CTA: 50.dp CircleShape #FFFFFF button
            val saveInteraction = remember { MutableInteractionSource() }
            val savePressed by saveInteraction.collectIsPressedAsState()
            val saveScale by animateFloatAsState(
                targetValue = if (savePressed) 0.96f else 1.0f,
                animationSpec = TrenCheckMotion.TactileBounceSpring,
                label = "sync_save_scale",
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    submitBalance()
                },
                interactionSource = saveInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .graphicsLayer {
                        scaleX = saveScale
                        scaleY = saveScale
                    },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrenCheckColors.PureWhite,
                    contentColor = TrenCheckColors.PureBlack,
                ),
                contentPadding = PaddingValues(horizontal = 20.dp),
            ) {
                Text(
                    text = "Save Balance",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp,
                )
            }
        }
    }
}
