package com.cleanmax.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CleanMaxColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    secondary = Color(0xFFB45309),
    tertiary = Color(0xFF2563EB),
    background = Color(0xFFF7F8FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFE8ECEF),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun CleanMaxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CleanMaxColors,
        content = content
    )
}
