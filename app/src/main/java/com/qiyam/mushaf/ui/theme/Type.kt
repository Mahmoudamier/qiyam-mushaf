package com.qiyam.mushaf.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.qiyam.mushaf.R

val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_bold, FontWeight.Bold),
)

val AmiriDisplay = FontFamily(
    Font(R.font.amiri_bold, FontWeight.Bold),
)

val AmiriQuran = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal),
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
    family: FontFamily = PlexArabic,
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    textDirection = TextDirection.Rtl,
)

val QiyamTypography = Typography(
    displayLarge = style(44, 58, FontWeight.Bold, AmiriDisplay),
    displayMedium = style(36, 48, FontWeight.Bold, AmiriDisplay),
    displaySmall = style(32, 44, FontWeight.Bold, AmiriDisplay),
    headlineLarge = style(28, 38, FontWeight.Bold, AmiriDisplay),
    headlineMedium = style(24, 34, FontWeight.Bold, AmiriDisplay),
    headlineSmall = style(21, 30, FontWeight.Bold, AmiriDisplay),
    titleLarge = style(20, 28, FontWeight.SemiBold),
    titleMedium = style(17, 25, FontWeight.SemiBold),
    titleSmall = style(15, 22, FontWeight.SemiBold),
    bodyLarge = style(16, 27, FontWeight.Normal),
    bodyMedium = style(14, 23, FontWeight.Normal),
    bodySmall = style(12.5f.toInt(), 20, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold),
    labelMedium = style(12, 18, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium),
)
