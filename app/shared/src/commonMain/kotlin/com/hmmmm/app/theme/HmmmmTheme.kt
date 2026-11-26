package com.hmmmm.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class HmmmmPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val pendingBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val tileCorrect: Color,
    val tilePresent: Color,
    val tileAbsent: Color,
    val keyDefault: Color,
    val keyText: Color,
    val sideDecorPrimary: Color,
    val sideDecorSecondary: Color,
)

fun resolveHmmmmPalette(darkMode: Boolean): HmmmmPalette {
    return if (darkMode) {
        HmmmmPalette(
            isDark = true,
            background = Color(0xFF121213),
            surface = Color(0xFF1A1A1C),
            surfaceVariant = Color(0xFF27272A),
            border = Color(0xFF3A3A3C),
            pendingBorder = Color(0xFF818384),
            textPrimary = Color(0xFFF8F8F8),
            textSecondary = Color(0xFFA1A1AA),
            accent = Color(0xFF538D4E),
            tileCorrect = Color(0xFF538D4E),
            tilePresent = Color(0xFFB59F3B),
            tileAbsent = Color(0xFF3A3A3C),
            keyDefault = Color(0xFF818384),
            keyText = Color.White,
            sideDecorPrimary = Color(0xFF538D4E).copy(alpha = 0.16f),
            sideDecorSecondary = Color(0xFFB59F3B).copy(alpha = 0.14f),
        )
    } else {
        HmmmmPalette(
            isDark = false,
            background = Color(0xFFFAFAFA),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFEFEFEF),
            border = Color(0xFFD3D6DA),
            pendingBorder = Color(0xFF878A8C),
            textPrimary = Color(0xFF121213),
            textSecondary = Color(0xFF565758),
            accent = Color(0xFF6AAA64),
            tileCorrect = Color(0xFF6AAA64),
            tilePresent = Color(0xFFC9B458),
            tileAbsent = Color(0xFF787C7E),
            keyDefault = Color(0xFFD3D6DA),
            keyText = Color(0xFF121213),
            sideDecorPrimary = Color(0xFF6AAA64).copy(alpha = 0.18f),
            sideDecorSecondary = Color(0xFFC9B458).copy(alpha = 0.18f),
        )
    }
}

val LocalHmmmmPalette = staticCompositionLocalOf {
    resolveHmmmmPalette(darkMode = true)
}

@Composable
fun HmmmmAppTheme(
    darkMode: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = resolveHmmmmPalette(darkMode = darkMode)
    val colorScheme = if (darkMode) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.tilePresent,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.tilePresent,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
        )
    }

    CompositionLocalProvider(LocalHmmmmPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}