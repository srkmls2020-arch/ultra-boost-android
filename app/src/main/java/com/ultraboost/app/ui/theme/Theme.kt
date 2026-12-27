package com.ultraboost.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val UltraBoostDarkColors = darkColorScheme(
    primary = UbPrimary,
    secondary = UbAccent,
    background = UbBg,
    surface = UbSurface,
    surfaceVariant = UbSurfaceAlt,
    onPrimary = UbBg,
    onSecondary = UbTextPrimary,
    onBackground = UbTextPrimary,
    onSurface = UbTextPrimary,
    onSurfaceVariant = UbTextSecondary,
    error = UbDanger
)

@Composable
fun UltraBoostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltraBoostDarkColors,
        typography = UltraBoostTypography,
        content = content
    )
}
