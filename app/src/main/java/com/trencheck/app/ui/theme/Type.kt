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

private val TomorrowGoogleFont = GoogleFont("Tomorrow")
private val CodaGoogleFont = GoogleFont("Coda")

/**
 * Primary display/heading font ("Tomorrow") for app header, screen & sheet titles,
 * large ₱ fare amounts, Beep card balances, station names, station codes, and primary CTA labels.
 */
val TomorrowFontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = TomorrowGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Normal,
    ),
    GoogleFontEntry(
        googleFont = TomorrowGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    GoogleFontEntry(
        googleFont = TomorrowGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    GoogleFontEntry(
        googleFont = TomorrowGoogleFont,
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
 * Secondary supporting font ("Coda") for micro-labels, status badges/pills,
 * helper subtitles, search placeholders, and bottom navigation labels.
 */
val CodaFontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = CodaGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Normal,
    ),
    GoogleFontEntry(
        googleFont = CodaGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Medium,
    ),
    GoogleFontEntry(
        googleFont = CodaGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.SemiBold,
    ),
    GoogleFontEntry(
        googleFont = CodaGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.Bold,
    ),
    GoogleFontEntry(
        googleFont = CodaGoogleFont,
        fontProvider = GoogleFontProvider,
        weight = FontWeight.ExtraBold,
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
    Font(
        familyName = DeviceFontFamilyName("sans-serif"),
        weight = FontWeight.ExtraBold,
    ),
)

/**
 * Dual-font Material 3 typography scale:
 * - TomorrowFontFamily: displayLarge..titleMedium (large/primary text)
 * - CodaFontFamily: titleSmall..labelSmall (small/supporting text)
 */
val TrenCheckTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.25).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = TomorrowFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = CodaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.5.sp,
    ),
)
