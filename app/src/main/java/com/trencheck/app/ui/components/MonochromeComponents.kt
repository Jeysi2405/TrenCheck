package com.trencheck.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.trencheck.app.ui.theme.TrenCheckColors

val TrenCheckCardShape = RoundedCornerShape(10.dp)
val TrenCheckButtonShape = RoundedCornerShape(8.dp)
val TrenCheckChipShape = RoundedCornerShape(6.dp)

@Composable
fun MonochromePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = TrenCheckButtonShape,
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
            style = MaterialTheme.typography.labelLarge,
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
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = TrenCheckButtonShape,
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
            style = MaterialTheme.typography.labelLarge,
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
    val borderColor = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder
    val borderWidth = if (selected) 1.5.dp else 1.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(width = borderWidth, color = borderColor, shape = TrenCheckCardShape)
            .semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick)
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
                    color = TrenCheckColors.PureWhite,
                )
                MonochromeTag(text = badge, inverted = selected)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TrenCheckColors.SecondaryText,
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        MonochromeCheckIndicator(selected = selected)
    }
}

@Composable
fun MonochromeCheckIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack)
            .border(
                width = 1.dp,
                color = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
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
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (inverted) TrenCheckColors.PureWhite else TrenCheckColors.PureBlack)
            .border(
                width = 1.dp,
                color = if (inverted) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                shape = RoundedCornerShape(4.dp),
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (inverted) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        )
    }
}

@Composable
fun MonochromeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(TrenCheckChipShape)
            .background(if (selected) TrenCheckColors.PureWhite else TrenCheckColors.CardSurface)
            .border(
                width = 1.dp,
                color = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                shape = TrenCheckChipShape,
            )
            .semantics { this.selected = selected }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.SecondaryText,
        )
    }
}

@Composable
fun OnboardingStepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (step in 1..totalSteps) {
            val isActive = step <= currentStep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isActive) TrenCheckColors.PureWhite else TrenCheckColors.HairlineBorder,
                    ),
            )
        }
    }
}
