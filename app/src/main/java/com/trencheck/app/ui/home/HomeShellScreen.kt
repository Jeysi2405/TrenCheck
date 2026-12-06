package com.trencheck.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.trencheck.app.data.local.db.BeepCardEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.MetroManilaStations
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.model.UserTransitPreferences
import com.trencheck.app.ui.components.MonochromeOutlinedButton
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.TrenCheckLogo
import com.trencheck.app.ui.theme.TrenCheckColors

@Composable
fun HomeShellScreen(
    preferences: UserTransitPreferences,
    activeBeepCard: BeepCardEntity?,
    onResetOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeStation = MetroManilaStations.findById(preferences.homeStationId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TrenCheckLogo(size = 36.dp, contentDescriptionText = null)
                Text(
                    text = "TRENCHECK",
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "ACTIVE SETUP",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TrenCheckCardShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape),
            ) {
                SummaryRow(
                    label = "COMMUTER TYPE",
                    value = when (preferences.commuterType) {
                        CommuterType.REGULAR -> "Regular (100%)"
                        CommuterType.DISCOUNTED -> "Discounted (50% Off)"
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                SummaryRow(
                    label = "DEFAULT TICKET",
                    value = when (preferences.defaultTicketMode) {
                        TicketMode.BEEP_CARD -> "Beep Card (Stored Value)"
                        TicketMode.SJT -> "Single Journey Ticket (SJT)"
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                SummaryRow(
                    label = "HOME STATION",
                    value = if (homeStation != null) {
                        "${homeStation.code} · ${homeStation.name} (${homeStation.line.code})"
                    } else {
                        "Not set"
                    },
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "BEEP CARD",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TrenCheckCardShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                    .padding(16.dp),
            ) {
                if (activeBeepCard != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeBeepCard.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = TrenCheckColors.PureWhite,
                        )
                        if (!activeBeepCard.lastFourDigits.isNullOrBlank()) {
                            MonochromeTag(text = "•••• ${activeBeepCard.lastFourDigits}")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = activeBeepCard.formattedBalance(),
                        style = MaterialTheme.typography.displaySmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Low balance warning below ${BeepCardEntity.formatPesoFromCentavos(activeBeepCard.lowBalanceThresholdCentavos)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                } else {
                    Text(
                        text = "No Beep card linked",
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (preferences.defaultTicketMode) {
                            TicketMode.SJT -> "SJT mode active. No balance deduction."
                            TicketMode.BEEP_CARD -> "Add a Beep card to track stored-value deductions."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            MonochromeOutlinedButton(
                text = "Run Onboarding Again",
                onClick = onResetOnboarding,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = TrenCheckColors.PureWhite,
        )
    }
}
