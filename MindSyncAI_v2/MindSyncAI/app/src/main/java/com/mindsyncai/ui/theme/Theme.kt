package com.mindsyncai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary          = TealPrimary,
    onPrimary        = TextOnTeal,
    primaryContainer = TealGlow,
    secondary        = PurpleAccent,
    onSecondary      = Color.White,
    secondaryContainer = PurpleGlow,
    tertiary         = CoralAccent,
    background       = DeepSpace,
    onBackground     = TextPrimary,
    surface          = GlassWhite,
    onSurface        = TextPrimary,
    surfaceVariant   = GlassWhiteMid,
    onSurfaceVariant = TextSecondary,
    outline          = GlassBorder,
    error            = CoralAccent,
)

@Composable
fun MindSyncAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = MindSyncTypography,
        content     = content,
    )
}
