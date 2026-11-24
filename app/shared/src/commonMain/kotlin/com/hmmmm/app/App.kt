package com.hmmmm.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.hmmmm.app.wordle.WordleScreen

private val HmmmmDarkColorScheme = darkColorScheme(
    primary = Color(0xFF538D4E),
    secondary = Color(0xFFB59F3B),
    background = Color(0xFF121213),
    surface = Color(0xFF121213),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun App() {
    MaterialTheme(
        colorScheme = HmmmmDarkColorScheme,
    ) {
        WordleScreen()
    }
}