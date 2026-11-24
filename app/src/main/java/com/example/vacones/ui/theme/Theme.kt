package com.example.vacones.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VaconesColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    secondary = ForestDark,
    background = Page,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    outline = OutlineSoft,
    error = Color(0xFFB3261E)
)

@Composable
fun VaconesTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VaconesColors, typography = Typography, content = content)
}
