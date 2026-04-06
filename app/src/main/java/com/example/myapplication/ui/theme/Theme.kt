package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7C4DFF),
    secondary = Color(0xFF00E5FF),
    background = Color(0xFF000000),
    surface = Color(0xFF0B0B0F),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color(0xFFEAEAF0),
    onSurface = Color(0xFFEAEAF0),
    error = Color(0xFFFF5252)
)

@Composable
fun MarketWiseInvestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content
    )
}