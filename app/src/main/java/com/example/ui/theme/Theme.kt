package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UltraAIDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnCyanDark,
    primaryContainer = CosmicSurfaceHigh,
    onPrimaryContainer = ElectricCyan,
    secondary = HologramIndigo,
    onSecondary = InkPrimary,
    secondaryContainer = CosmicSurface,
    onSecondaryContainer = InkPrimary,
    tertiary = HologramViolet,
    onTertiary = InkPrimary,
    background = CosmicVoid,
    onBackground = InkPrimary,
    surface = CosmicSurface,
    onSurface = InkPrimary,
    surfaceVariant = CosmicSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    outline = CosmicOutline,
    outlineVariant = CosmicOutline.copy(alpha = 0.6f),
    error = StatusErrorCoral,
    onError = CosmicVoid,
)

private val UltraAIShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun UltraAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltraAIDarkColorScheme,
        typography = AppTypography,
        shapes = UltraAIShapes,
        content = content,
    )
}

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    UltraAITheme(content = content)
}
