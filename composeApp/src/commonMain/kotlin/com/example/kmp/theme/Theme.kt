package com.example.kmp.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LuminaDarkColorScheme = darkColorScheme(
    primary          = NeonCyan,
    onPrimary        = NightBlack,
    primaryContainer = GlowCyan,
    secondary        = NeonPurple,
    onSecondary      = TextPrimary,
    tertiary         = NeonPink,
    background       = NightBlack,
    onBackground     = TextPrimary,
    surface          = DarkSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    outline          = BorderColor,
    error            = Color(0xFFFF5252),
)

@Composable
fun LuminaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuminaDarkColorScheme,
        content     = content
    )
}
