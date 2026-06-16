package com.carhire.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val PrimaryRed = Color(0xFFC62828)
val PrimaryRedDark = Color(0xFFEF5350)
val DeepRed = Color(0xFF8E0000)
val AccentWhite = Color(0xFFFFFFFF)
val SuccessGreen = Color(0xFF2E7D32)
val ErrorRed = Color(0xFFB71C1C)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF121212)
val CardLight = Color(0xFFFFFFFF)
val CardDark = Color(0xFF1E1E1E)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEBEE),
    onPrimaryContainer = DeepRed,
    secondary = Color(0xFF424242),
    onSecondary = Color.White,
    tertiary = Color(0xFF212121),
    background = SurfaceLight,
    onBackground = Color(0xFF1A1C1E),
    surface = CardLight,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFFBDBDBD),
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryRedDark,
    onPrimary = DeepRed,
    primaryContainer = Color(0xFF5D1F1F),
    onPrimaryContainer = Color(0xFFFFCDD2),
    secondary = Color(0xFFE0E0E0),
    onSecondary = Color(0xFF212121),
    tertiary = AccentWhite,
    background = SurfaceDark,
    onBackground = Color(0xFFF5F5F5),
    surface = CardDark,
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFE0E0E0),
    outline = Color(0xFF757575),
    error = Color(0xFFEF5350)
)

data class ExtendedColors(
    val success: Color = SuccessGreen,
    val rating: Color = Color(0xFFFFB300),
    val shimmerBase: Color = Color(0xFFEEEEEE),
    val shimmerHighlight: Color = Color(0xFFFAFAFA),
    val gradientStart: Color = PrimaryRed,
    val gradientEnd: Color = DeepRed
)

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

val LocalDarkThemeOverride = staticCompositionLocalOf { false }

@Composable
fun CarHireTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDarkThemeOverride: Boolean = false,
    content: @Composable () -> Unit
) {
    val effectiveDarkTheme = if (useDarkThemeOverride) darkTheme else isSystemInDarkTheme()
    val colorScheme = if (effectiveDarkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (effectiveDarkTheme) {
        ExtendedColors(
            shimmerBase = Color(0xFF2C2C2C),
            shimmerHighlight = Color(0xFF3A3A3A),
            gradientStart = PrimaryRedDark,
            gradientEnd = DeepRed
        )
    } else {
        ExtendedColors()
    }

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        LocalDarkThemeOverride provides useDarkThemeOverride
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CarHireTypography,
            content = content
        )
    }
}

object CarHireThemeExtras {
    val extendedColors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}
