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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.MonochromeOptionCard
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme
import java.util.Locale

@Composable
fun OnboardingFareTicketStep(
    commuterType: CommuterType,
    ticketMode: TicketMode,
    onSelectCommuterType: (CommuterType) -> Unit,
    onSelectTicketMode: (TicketMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sampleBaseFarePesos = 20.0
    val appliedSampleFare = sampleBaseFarePesos * commuterType.discountMultiplier
    val formattedSampleFare = String.format(Locale.US, "₱%.2f", appliedSampleFare)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Fare & Ticket",
            style = MaterialTheme.typography.headlineMedium,
            color = TrenCheckColors.PureWhite,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Set your fare class and default ticket.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "COMMUTER TYPE",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MonochromeOptionCard(
                title = "Regular",
                subtitle = "Standard stored-value and SJT rate.",
                badge = "100%",
                selected = commuterType == CommuterType.REGULAR,
                onClick = { onSelectCommuterType(CommuterType.REGULAR) },
            )
            MonochromeOptionCard(
                title = "Discounted",
                subtitle = "Student, Senior Citizen, or PWD.",
                badge = "50% OFF",
                selected = commuterType == CommuterType.DISCOUNTED,
                onClick = { onSelectCommuterType(CommuterType.DISCOUNTED) },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "DEFAULT TICKET",
            style = MaterialTheme.typography.labelMedium,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MonochromeOptionCard(
                title = "Beep Card",
                subtitle = "Deducts stored-value fare from local balance.",
                badge = "STORED VALUE",
                selected = ticketMode == TicketMode.BEEP_CARD,
                onClick = { onSelectTicketMode(TicketMode.BEEP_CARD) },
            )
            MonochromeOptionCard(
                title = "Single Journey Ticket",
                subtitle = "Shows SJT fare. No card balance deduction.",
                badge = "SJT",
                selected = ticketMode == TicketMode.SJT,
                onClick = { onSelectTicketMode(TicketMode.SJT) },
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TrenCheckCardShape)
                .background(TrenCheckColors.CardSurface)
                .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SAMPLE ₱20.00 FARE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.SecondaryText,
                )
                Text(
                    text = formattedSampleFare,
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (ticketMode) {
                    TicketMode.BEEP_CARD -> "Logged rides deduct from your active Beep card."
                    TicketMode.SJT -> "Logged rides do not deduct from any Beep card."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun OnboardingFareTicketStepPreview() {
    TrenCheckTheme {
        OnboardingFareTicketStep(
            commuterType = CommuterType.DISCOUNTED,
            ticketMode = TicketMode.BEEP_CARD,
            onSelectCommuterType = {},
            onSelectTicketMode = {},
        )
    }
}
