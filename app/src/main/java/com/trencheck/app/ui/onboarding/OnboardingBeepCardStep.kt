package com.trencheck.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trencheck.app.data.local.db.BeepCardEntity
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.MonochromeChip
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

private val QUICK_BALANCES_PESOS = listOf(50, 100, 200, 500)
private val LOW_BALANCE_THRESHOLDS_CENTAVOS = listOf(2_000L, 3_000L, 5_000L)

@Composable
fun OnboardingBeepCardStep(
    ticketMode: TicketMode,
    cardLabel: String,
    balanceInput: String,
    lowBalanceThresholdCentavos: Long,
    lastFourDigitsInput: String,
    errorMessage: String?,
    onCardLabelChange: (String) -> Unit,
    onBalanceInputChange: (String) -> Unit,
    onQuickBalanceSelected: (Int) -> Unit,
    onLowBalanceThresholdSelected: (Long) -> Unit,
    onLastFourDigitsChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TrenCheckColors.PureWhite,
        unfocusedTextColor = TrenCheckColors.PureWhite,
        cursorColor = TrenCheckColors.PureWhite,
        focusedContainerColor = TrenCheckColors.CardSurface,
        unfocusedContainerColor = TrenCheckColors.CardSurface,
        focusedBorderColor = TrenCheckColors.PureWhite,
        unfocusedBorderColor = TrenCheckColors.HairlineBorder,
        focusedPlaceholderColor = TrenCheckColors.SecondaryText,
        unfocusedPlaceholderColor = TrenCheckColors.SecondaryText,
        focusedPrefixColor = TrenCheckColors.PureWhite,
        unfocusedPrefixColor = TrenCheckColors.PureWhite,
        errorBorderColor = TrenCheckColors.PureWhite,
        errorContainerColor = TrenCheckColors.CardSurface,
        errorTextColor = TrenCheckColors.PureWhite,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Beep Card",
            style = MaterialTheme.typography.headlineMedium,
            color = TrenCheckColors.PureWhite,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when (ticketMode) {
                TicketMode.BEEP_CARD -> "Enter the balance from your last gate tap."
                TicketMode.SJT -> "SJT mode is active. Adding a backup Beep card is optional."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Balance input
        Text(
            text = "CURRENT BALANCE",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = balanceInput,
            onValueChange = onBalanceInputChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = TrenCheckButtonShape,
            textStyle = MaterialTheme.typography.headlineSmall,
            prefix = {
                Text(
                    text = "₱ ",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrenCheckColors.PureWhite,
                )
            },
            placeholder = {
                Text(
                    text = "0.00",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrenCheckColors.SecondaryText,
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
            ),
            colors = fieldColors,
            isError = errorMessage != null,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val parsedCentavos = parsePesoInputToCentavos(balanceInput)
            QUICK_BALANCES_PESOS.forEach { pesos ->
                val targetCentavos = pesos * 100L
                MonochromeChip(
                    label = "₱$pesos",
                    selected = parsedCentavos == targetCentavos,
                    onClick = { onQuickBalanceSelected(pesos) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "! $errorMessage",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TrenCheckCardShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.PureWhite, TrenCheckCardShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Card name
        Text(
            text = "CARD LABEL",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = cardLabel,
            onValueChange = onCardLabelChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = TrenCheckButtonShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = {
                Text(
                    text = OnboardingUiState.DEFAULT_CARD_LABEL,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TrenCheckColors.SecondaryText,
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = fieldColors,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Low balance threshold
        Text(
            text = "LOW BALANCE WARNING",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LOW_BALANCE_THRESHOLDS_CENTAVOS.forEach { threshold ->
                val pesos = threshold / 100L
                MonochromeChip(
                    label = "Below ₱$pesos",
                    selected = lowBalanceThresholdCentavos == threshold,
                    onClick = { onLowBalanceThresholdSelected(threshold) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Optional last 4 digits
        Text(
            text = "LAST 4 DIGITS (OPTIONAL)",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = lastFourDigitsInput,
            onValueChange = onLastFourDigitsChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = TrenCheckButtonShape,
            textStyle = MaterialTheme.typography.titleMedium,
            placeholder = {
                Text(
                    text = "0000",
                    style = MaterialTheme.typography.titleMedium,
                    color = TrenCheckColors.SecondaryText,
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            colors = fieldColors,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "No NFC needed. Leave balance blank or tap Skip to add a card later.",
            style = MaterialTheme.typography.bodySmall,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun OnboardingBeepCardStepPreview() {
    TrenCheckTheme {
        OnboardingBeepCardStep(
            ticketMode = TicketMode.BEEP_CARD,
            cardLabel = "Main Beep",
            balanceInput = "150.00",
            lowBalanceThresholdCentavos = BeepCardEntity.DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS,
            lastFourDigitsInput = "4821",
            errorMessage = null,
            onCardLabelChange = {},
            onBalanceInputChange = {},
            onQuickBalanceSelected = {},
            onLowBalanceThresholdSelected = {},
            onLastFourDigitsChange = {},
        )
    }
}
