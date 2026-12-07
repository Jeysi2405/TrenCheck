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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.TrenSitLogo
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

@Composable
fun OnboardingWelcomeStep(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            TrenSitLogo(
                size = 88.dp,
                contentDescriptionText = "TrenSit logo",
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome to TrenSit",
                style = MaterialTheme.typography.displaySmall,
                color = TrenCheckColors.PureWhite,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Offline rail guide for LRT-1, LRT-2, and MRT-3.",
                style = MaterialTheme.typography.bodyLarge,
                color = TrenCheckColors.SecondaryText,
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TrenCheckCardShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape),
            ) {
                CapabilityRow(
                    icon = Icons.Rounded.CreditCard,
                    title = "Beep Balance",
                    detail = "Log trips to deduct stored-value fares. No NFC required.",
                )
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                CapabilityRow(
                    icon = Icons.Rounded.DirectionsTransit,
                    title = "Fares & Gates",
                    detail = "Station fares, line transfers, and platform sides offline.",
                )
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                CapabilityRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Stop Alert",
                    detail = "Vibrate one station before your exit.",
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
        ) {
            Text(
                text = "51 STATIONS · LRT-1 (CAVITE EXT.) · LRT-2 · MRT-3",
                style = MaterialTheme.typography.labelSmall,
                color = TrenCheckColors.SecondaryText,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "All data stays on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
        }
    }
}

@Composable
private fun CapabilityRow(
    icon: ImageVector,
    title: String,
    detail: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TrenCheckColors.PureWhite,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TrenCheckColors.PureWhite,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = TrenCheckColors.SecondaryText,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun OnboardingWelcomeStepPreview() {
    TrenCheckTheme {
        OnboardingWelcomeStep()
    }
}
