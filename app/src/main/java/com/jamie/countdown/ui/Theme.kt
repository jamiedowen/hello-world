package com.jamie.countdown.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

private val scheme = darkColorScheme(
    primary = Color(0xFFC9B8FF),
    onPrimary = Color(0xFF1E1440),
    primaryContainer = Color(0xFF3A2C5A),
    onPrimaryContainer = Color(0xFFEDE6FF),
    background = Color(0xFF0E0C12),
    surface = Color(0xFF0E0C12),
    surfaceContainer = Color(0xFF17141D),
    surfaceContainerHigh = Color(0xFF1F1B27),
    surfaceContainerHighest = Color(0xFF282331),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = scheme, content = content)

@Composable
fun assetFont(file: String): FontFamily {
    val am = LocalContext.current.assets
    return FontFamily(Font("fonts/$file", am))
}
