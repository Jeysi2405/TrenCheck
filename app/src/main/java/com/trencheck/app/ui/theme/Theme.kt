package com.trencheck.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TrenCheckMonochromeColorScheme = darkColorScheme(
    primary = TrenCheckColors.PureWhite,
    onPrimary = TrenCheckColors.PureBlack,
    primaryContainer = TrenCheckColors.PureWhite,
    onPrimaryContainer = TrenCheckColors.PureBlack,
    secondary = TrenCheckColors.PureWhite,
    onSecondary = TrenCheckColors.PureBlack,
    secondaryContainer = TrenCheckColors.CardSurface,
    onSecondaryContainer = TrenCheckColors.PureWhite,
    tertiary = TrenCheckColors.SecondaryText,
    onTertiary = TrenCheckColors.PureBlack,
    tertiaryContainer = TrenCheckColors.CardSurface,
    onTertiaryContainer = TrenCheckColors.PureWhite,
    background = TrenCheckColors.PureBlack,
    onBackground = TrenCheckColors.PureWhite,
    surface = TrenCheckColors.PureBlack,
    onSurface = TrenCheckColors.PureWhite,
    surfaceVariant = TrenCheckColors.CardSurface,
    onSurfaceVariant = TrenCheckColors.SecondaryText,
    surfaceTint = TrenCheckColors.PureBlack,
    surfaceContainerLowest = TrenCheckColors.PureBlack,
    surfaceContainerLow = TrenCheckColors.CardSurface,
    surfaceContainer = TrenCheckColors.CardSurface,
    surfaceContainerHigh = TrenCheckColors.CardSurface,
    surfaceContainerHighest = TrenCheckColors.CardSurface,
    inverseSurface = TrenCheckColors.PureWhite,
    inverseOnSurface = TrenCheckColors.PureBlack,
    inversePrimary = TrenCheckColors.PureBlack,
    outline = TrenCheckColors.PureWhite,
    outlineVariant = TrenCheckColors.HairlineBorder,
    scrim = TrenCheckColors.PureBlack,
    // Strictly monochrome: validation/warning uses high-contrast white on dark card
    error = TrenCheckColors.PureWhite,
    onError = TrenCheckColors.PureBlack,
    errorContainer = TrenCheckColors.CardSurface,
    onErrorContainer = TrenCheckColors.PureWhite,
)

@Composable
fun TrenCheckTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TrenCheckMonochromeColorScheme,
        typography = TrenCheckTypography,
        content = content,
    )
}
