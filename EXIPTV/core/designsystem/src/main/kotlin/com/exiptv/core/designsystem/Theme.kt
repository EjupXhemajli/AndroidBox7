package com.exiptv.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Markenfarben, abgeleitet aus dem EXIPTV-Logo (Violett/Blau auf Dunkelnavy). */
object ExColors {
    val Background = Color(0xFF0A0B1E)
    val Surface = Color(0xFF141631)
    val SurfaceVariant = Color(0xFF1C1F42)
    val Primary = Color(0xFF9B6DFF)
    val Secondary = Color(0xFF34B8F6)
    val OnBackground = Color(0xFFE9EAF5)
    val OnSurfaceMuted = Color(0xFF9EA2C4)
    val FocusBorder = Color(0xFFB794FF)
}

private val DarkColors = darkColorScheme(
    primary = ExColors.Primary,
    onPrimary = Color.White,
    secondary = ExColors.Secondary,
    onSecondary = Color.Black,
    background = ExColors.Background,
    onBackground = ExColors.OnBackground,
    surface = ExColors.Surface,
    onSurface = ExColors.OnBackground,
    surfaceVariant = ExColors.SurfaceVariant,
    onSurfaceVariant = ExColors.OnSurfaceMuted,
)

@Composable
fun ExIptvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content,
    )
}
