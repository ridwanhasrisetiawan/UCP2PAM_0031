package com.example.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenDarkest,
    secondary = ClayPrimary,
    onSecondary = Color.White,
    secondaryContainer = ClaySoft,
    onSecondaryContainer = ClayDark,
    tertiary = AmberPrimary,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = ClayDark,
    background = CanvasLight,
    onBackground = InkStrong,
    surface = Color.White,
    onSurface = InkStrong,
    surfaceVariant = GreenPale,
    onSurfaceVariant = InkMedium,
    outline = LineSoft,
    outlineVariant = LineSoft,
    error = RedPrimary,
    onError = Color.White,
    errorContainer = RedSoft,
    onErrorContainer = RedPrimary,
)

private val DarkColors = darkColorScheme(
    primary = GreenBright,
    onPrimary = GreenDarkest,
    primaryContainer = GreenDeep,
    onPrimaryContainer = GreenSoft,
    secondary = Color(0xFFE0B183),
    onSecondary = ClayDark,
    secondaryContainer = ClayDark,
    onSecondaryContainer = ClaySoft,
    tertiary = Color(0xFFF3C06B),
    onTertiary = ClayDark,
    tertiaryContainer = Color(0xFF4A3100),
    onTertiaryContainer = AmberSoft,
    background = CanvasDark,
    onBackground = Color(0xFFE6EFE8),
    surface = SurfaceDark,
    onSurface = Color(0xFFE6EFE8),
    surfaceVariant = SurfaceDarkHigh,
    onSurfaceVariant = Color(0xFFB9C7BE),
    outline = Color(0xFF3A4A40),
    outlineVariant = Color(0xFF2A362E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Dynamic color sengaja dimatikan supaya warna brand TernakKU konsisten
 * di semua perangkat (penting saat demo).
 */
@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
