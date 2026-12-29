package com.qiyam.mushaf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val QiyamColors = lightColorScheme(
    primary = Forest,
    onPrimary = Paper,
    primaryContainer = Sage,
    onPrimaryContainer = ForestDeep,
    secondary = Gold,
    onSecondary = Ink,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = ForestDeep,
    tertiary = ForestSoft,
    onTertiary = Paper,
    tertiaryContainer = SageDeep,
    onTertiaryContainer = ForestDeep,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = SageLight,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = ColorTokens.SurfaceLow,
    surfaceContainer = ColorTokens.SurfaceContainer,
    surfaceContainerHigh = ColorTokens.SurfaceHigh,
    outline = Line,
    outlineVariant = Line,
    error = ErrorRed,
    onError = Paper,
)

private object ColorTokens {
    val SurfaceLow = androidx.compose.ui.graphics.Color(0xFFFCFAF3)
    val SurfaceContainer = androidx.compose.ui.graphics.Color(0xFFF6F2E7)
    val SurfaceHigh = androidx.compose.ui.graphics.Color(0xFFEFE9DB)
}

val QiyamShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

/**
 * Qiyam is intentionally light-only: the reading surface is always warm paper.
 * The whole app is laid out right-to-left regardless of the device language.
 */
@Composable
fun QiyamTheme(content: @Composable () -> Unit) {
    @Suppress("UNUSED_VARIABLE")
    val ignoredSystemDark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = QiyamColors,
            typography = QiyamTypography,
            shapes = QiyamShapes,
            content = content,
        )
    }
}
