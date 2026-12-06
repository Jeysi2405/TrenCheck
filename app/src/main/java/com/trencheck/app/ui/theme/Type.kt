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

private val QuestrialGoogleFont = GoogleFont("Questrial")

/**
 * Unified geometric sans-serif font ("Questrial") across the entire TrenCheck app.
 * Questrial ships natively as 400 Regular; explicit weight entries keep every Material 3
 * weight slot mapped to Questrial while visual hierarchy is driven by size, monochrome
 * contrast (#FFFFFF vs #A3A3A3 vs #737373), and letter-spacing.
 */
val QuestrialFontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = QuestrialGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Normal,
    ),
    GoogleFontEntry(
        googleFont = QuestrialGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    GoogleFontEntry(
        googleFont = QuestrialGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    GoogleFontEntry(
        googleFont = QuestrialGoogleFont,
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
 * Unified Questrial Material 3 typography scale:
 * - displayLarge / headlineLarge (Fare amounts & Beep balance): 34.sp, -0.5.sp tracking
 * - titleLarge / titleMedium (App header, station names, sheet titles): 18.sp–20.sp
 * - bodyLarge / bodyMedium (Station list items, gate instructions): 14.sp–15.sp
 * - labelMedium / labelSmall (Micro-labels FROM/TO, pills, nav labels): 10.sp–12.sp, 0.6.sp tracking
 */
val TrenCheckTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.6.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = QuestrialFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
    ),
)
