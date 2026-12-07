package com.trencheck.app.ui.cards

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlassSheet
import com.trencheck.app.ui.theme.tactileClickable
import java.util.Locale

private val CardSheetDragHandleColor = Color(0x4DFFFFFF)
private val FlatInputFill = Color(0xFF111111)
private val FlatChipFill = Color(0xFF141414)
private val FlatIconControlFill = Color(0xFF1A1A1A)
private val FlatControlBorder = Color(0xFF2E2E2E)
private val QUICK_BALANCE_PESOS = listOf(50, 100, 200, 500)
private val THRESHOLD_PRESETS_PESOS = listOf(15, 20, 30, 50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardSheet(
    existingCard: BeepCardEntity?,
    onSave: (label: String, balanceCentavos: Long, thresholdCentavos: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current

    var label by remember(existingCard?.id) {
        mutableStateOf(existingCard?.label ?: "")
    }
    var balanceText by remember(existingCard?.id) {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                (existingCard?.balanceCentavos ?: 10_000L) / 100.0,
            ),
        )
    }
    var selectedThresholdCentavos by remember(existingCard?.id) {
        mutableLongStateOf(
            existingCard?.lowBalanceThresholdCentavos ?: BeepCardEntity.DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS,
        )
    }
    var isLabelFocused by remember { mutableStateOf(false) }
    var isBalanceFocused by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedBalance = remember(balanceText) { parsePesoInputToCentavos(balanceText) }

    fun submit() {
        val balanceCentavos = parsePesoInputToCentavos(balanceText)
        if (balanceCentavos == null) {
            errorText = "Enter an amount from ₱0.00 to ₱10,000.00."
            return
        }
        val cleanLabel = label.trim().ifEmpty { existingCard?.label ?: "Daily Beep" }
        onSave(cleanLabel, balanceCentavos, selectedThresholdCentavos)
        onDismiss()
    }

    val labelBorderColor by animateColorAsState(
        targetValue = if (isLabelFocused) TrenCheckColors.PureWhite else FlatControlBorder,
        animationSpec = tween(160),
        label = "card_label_border_color",
    )
    val labelBorderWidth by animateDpAsState(
        targetValue = if (isLabelFocused) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "card_label_border_width",
    )
    val balanceBorderColor by animateColorAsState(
        targetValue = if (isBalanceFocused) TrenCheckColors.PureWhite else FlatControlBorder,
        animationSpec = tween(160),
        label = "card_balance_border_color",
    )
    val balanceBorderWidth by animateDpAsState(
        targetValue = if (isBalanceFocused) 1.5.dp else 1.dp,
        animationSpec = tween(160),
        label = "card_balance_border_width",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = Color.Transparent,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedDarkGlassSheet(shape = TrenCheckBottomSheetShape)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            // Frosted white drag handle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(CardSheetDragHandleColor),
                )
            }

            // Glassmorphic Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existingCard == null) "Add Beep Card" else "Edit Beep Card",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .tactileClickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(FlatIconControlFill)
                            .border(1.dp, FlatControlBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Card Label (CircleShape 48.dp smoked glass pill input)
            Text(
                text = "CARD LABEL",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = RailGlassColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(FlatInputFill)
                    .border(labelBorderWidth, labelBorderColor, CircleShape)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (label.isEmpty()) {
                        Text(
                            text = "e.g., Daily Beep",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = RailGlassColors.MicroLabelText,
                        )
                    }
                    BasicTextField(
                        value = label,
                        onValueChange = { label = it.take(24) },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = TrenCheckColors.PureWhite,
                        ),
                        cursorBrush = SolidColor(TrenCheckColors.PureWhite),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isLabelFocused = it.isFocused },
                    )
                }
                if (label.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 38.dp, minHeight = 38.dp)
                            .tactileClickable(role = Role.Button) { label = "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(FlatIconControlFill)
                                .border(1.dp, FlatControlBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear label",
                                tint = RailGlassColors.SecondaryText,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Current Balance (₱) (CircleShape 50.dp smoked glass currency input + 4 quick-set chips)
            Text(
                text = "CURRENT BALANCE (₱)",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = RailGlassColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(FlatInputFill)
                    .border(balanceBorderWidth, balanceBorderColor, CircleShape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "₱",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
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
                            fontSize = 18.sp,
                            color = RailGlassColors.MicroLabelText,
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
                            fontSize = 18.sp,
                            color = TrenCheckColors.PureWhite,
                        ),
                        cursorBrush = SolidColor(TrenCheckColors.PureWhite),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isBalanceFocused = it.isFocused },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QUICK_BALANCE_PESOS.forEach { pesos ->
                    val targetCentavos = pesos * 100L
                    val isSelected = parsedBalance == targetCentavos
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) TrenCheckColors.PureBlack else RailGlassColors.SecondaryText,
                        animationSpec = tween(160),
                        label = "quick_bal_text_$pesos",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(TrenCheckColors.PureWhite)
                                } else {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(FlatChipFill)
                                        .border(1.dp, FlatControlBorder, CircleShape)
                                },
                            )
                            .tactileClickable(role = Role.Button) {
                                balanceText = String.format(Locale.US, "%.2f", pesos.toDouble())
                                errorText = null
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "₱$pesos",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Low-Balance Alert (₱) — 4 quick-select glass CircleShape pills
            Text(
                text = "LOW-BALANCE ALERT (₱)",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = RailGlassColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                THRESHOLD_PRESETS_PESOS.forEach { pesos ->
                    val presetCentavos = pesos * 100L
                    val isSelected = selectedThresholdCentavos == presetCentavos
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) TrenCheckColors.PureBlack else RailGlassColors.SecondaryText,
                        animationSpec = tween(160),
                        label = "threshold_text_$pesos",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(TrenCheckColors.PureWhite)
                                } else {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(FlatChipFill)
                                        .border(1.dp, FlatControlBorder, CircleShape)
                                },
                            )
                            .tactileClickable(role = Role.RadioButton) {
                                selectedThresholdCentavos = presetCentavos
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "₱$pesos",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "! $errorText",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Primary CTA: Full-width 50.dp CircleShape frosted white crystal glass Save Card button
            val saveInteraction = remember { MutableInteractionSource() }
            val savePressed by saveInteraction.collectIsPressedAsState()
            val saveScale by animateFloatAsState(
                targetValue = if (savePressed) 0.96f else 1.0f,
                animationSpec = TrenCheckMotion.TactileBounceSpring,
                label = "add_edit_card_save_scale",
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .graphicsLayer {
                        scaleX = saveScale
                        scaleY = saveScale
                    }
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureWhite)
                    .clickable(
                        interactionSource = saveInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            submit()
                        },
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Save Card",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.2.sp,
                    color = TrenCheckColors.PureBlack,
                )
            }
        }
    }
}
