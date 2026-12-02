package com.lawfirm.manager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EAF6),
    onPrimaryContainer = NavyDark,
    secondary = GoldAccent,
    onSecondary = NavyDark,
    secondaryContainer = Color(0xFFFDF6E7),
    onSecondaryContainer = Color(0xFF4E3B10),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFECEFF5),
    onSurfaceVariant = TextSecondaryLight
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    onPrimary = NavyDark,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = Color.White,
    secondary = GoldLight,
    onSecondary = NavyDark,
    background = BackgroundDark,
    onBackground = Color(0xFFF1F3F9),
    surface = SurfaceDark,
    onSurface = Color(0xFFF1F3F9),
    surfaceVariant = Color(0xFF212B45),
    onSurfaceVariant = Color(0xFFB0B8CC)
)

@Composable
fun LawFirmTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = LawFirmTypography,
        content = content
    )
}
