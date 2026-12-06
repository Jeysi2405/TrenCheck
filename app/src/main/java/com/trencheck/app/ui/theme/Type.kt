package com.trencheck.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font as GoogleFontEntry
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.trencheck.app.R

private val GoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val UrbanistGoogleFont = GoogleFont("Urbanist")

/**
 * Unified geometric sans-serif font ("Urbanist") across the entire TrenCheck app,
 * loading explicit 400 (Regular), 500 (Medium), 600 (SemiBold), and 700 (Bold) weights
 * for crisp visual and typographic hierarchy.
 */
val UrbanistFontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = UrbanistGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Normal,
    ),
    GoogleFontEntry(
        googleFont = UrbanistGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    GoogleFontEntry(
        googleFont = UrbanistGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    GoogleFontEntry(
        googleFont = UrbanistGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Bold,
    ),
    // Local fallback when offline / GMS unavailable
    Font(
        familyName = DeviceFontFamilyName("sans-serif"),
        weight = FontWeight.Normal,
    ),
    Font(
        familyName = DeviceFontFamilyName("sans-serif-medium"),
        weight = FontWeight.Medium,
    ),
    Font(
        familyName = DeviceFontFamilyName("sans-serif-medium"),
        weight = FontWeight.SemiBold,
    ),
    Font(
        familyName = DeviceFontFamilyName("sans-serif"),
        weight = FontWeight.Bold,
    ),
)

/**
 * Urbanist Material 3 typography scale:
 * - displayLarge / headlineLarge (Primary Fare & Balance Numerals): Bold 36.sp, -0.5.sp tracking
 * - titleLarge (App Wordmark & Screen/Sheet Titles): Bold 20.sp
 * - titleMedium (Station Names & Section Headers): SemiBold 18.sp
 * - labelLarge (Primary CTA Buttons): SemiBold 14.sp, 0.2.sp tracking
 * - bodyMedium (Supporting Metadata & Subtitles): Regular 13.sp
 * - labelSmall (Micro-labels, Badges, Nav Labels): 10.sp–11.sp, 0.5.sp tracking
 */
val TrenCheckTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)
