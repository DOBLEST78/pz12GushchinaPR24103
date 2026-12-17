package com.example.pz12gushchinapr24103.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF74553C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCBD),
    onPrimaryContainer = Color(0xFF2A1708),
    background = Color(0xFFFFF8F1),
    surface = Color(0xFFFFF8F1),
    surfaceVariant = Color(0xFFEDE0D4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8BF9B),
    onPrimary = Color(0xFF432B17),
    primaryContainer = Color(0xFF593D28),
    onPrimaryContainer = Color(0xFFFFDCBD),
    background = Color(0xFF19130F),
    surface = Color(0xFF211A15),
    surfaceVariant = Color(0xFF40362E)
)

@Composable
fun CatalogTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
