package com.hmmmm.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class HmmmmThemeStyle(
    val displayName: String,
    val subtitle: String,
) {
    CLASSIC("Classic", "Signature green & gold tiles"),
    BOTANICAL("Botanical", "Sage leaf, terracotta & linen"),
    ARCADE("Neon Arcade", "Electric cyan, amber & midnight"),
    EDITORIAL("Editorial", "Newsprint ink & warm ochre"),
}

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

fun resolveHmmmmPalette(
    style: HmmmmThemeStyle,
    darkMode: Boolean,
): HmmmmPalette {
    return when (style) {
        HmmmmThemeStyle.CLASSIC -> if (darkMode) {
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

        HmmmmThemeStyle.BOTANICAL -> if (darkMode) {
            HmmmmPalette(
                isDark = true,
                background = Color(0xFF131A17),
                surface = Color(0xFF1B2420),
                surfaceVariant = Color(0xFF25322C),
                border = Color(0xFF364840),
                pendingBorder = Color(0xFF7FA393),
                textPrimary = Color(0xFFEFF5F1),
                textSecondary = Color(0xFF9DB2A8),
                accent = Color(0xFF4F9D7A),
                tileCorrect = Color(0xFF4F9D7A),
                tilePresent = Color(0xFFD48C46),
                tileAbsent = Color(0xFF2D3A34),
                keyDefault = Color(0xFF455950),
                keyText = Color(0xFFEFF5F1),
                sideDecorPrimary = Color(0xFF4F9D7A).copy(alpha = 0.20f),
                sideDecorSecondary = Color(0xFFD48C46).copy(alpha = 0.16f),
            )
        } else {
            HmmmmPalette(
                isDark = false,
                background = Color(0xFFF5F3ED),
                surface = Color(0xFFFDFCF9),
                surfaceVariant = Color(0xFFE8E3D7),
                border = Color(0xFFCEC7B6),
                pendingBorder = Color(0xFF7A8B7E),
                textPrimary = Color(0xFF1E2923),
                textSecondary = Color(0xFF5A6860),
                accent = Color(0xFF3E8464),
                tileCorrect = Color(0xFF3E8464),
                tilePresent = Color(0xFFD17A38),
                tileAbsent = Color(0xFF8A8E88),
                keyDefault = Color(0xFFDDD7C7),
                keyText = Color(0xFF1E2923),
                sideDecorPrimary = Color(0xFF3E8464).copy(alpha = 0.18f),
                sideDecorSecondary = Color(0xFFD17A38).copy(alpha = 0.16f),
            )
        }

        HmmmmThemeStyle.ARCADE -> if (darkMode) {
            HmmmmPalette(
                isDark = true,
                background = Color(0xFF0D0F1A),
                surface = Color(0xFF151829),
                surfaceVariant = Color(0xFF1F243D),
                border = Color(0xFF313961),
                pendingBorder = Color(0xFF38BDF8),
                textPrimary = Color(0xFFF1F5F9),
                textSecondary = Color(0xFF94A3B8),
                accent = Color(0xFF10B981),
                tileCorrect = Color(0xFF10B981),
                tilePresent = Color(0xFFF59E0B),
                tileAbsent = Color(0xFF272D4A),
                keyDefault = Color(0xFF38426B),
                keyText = Color.White,
                sideDecorPrimary = Color(0xFF38BDF8).copy(alpha = 0.18f),
                sideDecorSecondary = Color(0xFFE879F9).copy(alpha = 0.15f),
            )
        } else {
            HmmmmPalette(
                isDark = false,
                background = Color(0xFFF1F5F9),
                surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFE2E8F0),
                border = Color(0xFFCBD5E1),
                pendingBorder = Color(0xFF0284C7),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF475569),
                accent = Color(0xFF059669),
                tileCorrect = Color(0xFF059669),
                tilePresent = Color(0xFFD97706),
                tileAbsent = Color(0xFF64748B),
                keyDefault = Color(0xFFCBD5E1),
                keyText = Color(0xFF0F172A),
                sideDecorPrimary = Color(0xFF0284C7).copy(alpha = 0.16f),
                sideDecorSecondary = Color(0xFFD946EF).copy(alpha = 0.14f),
            )
        }

        HmmmmThemeStyle.EDITORIAL -> if (darkMode) {
            HmmmmPalette(
                isDark = true,
                background = Color(0xFF191716),
                surface = Color(0xFF23201E),
                surfaceVariant = Color(0xFF302C29),
                border = Color(0xFF47413D),
                pendingBorder = Color(0xFFA89F96),
                textPrimary = Color(0xFFF5F0EB),
                textSecondary = Color(0xFFB5ACA3),
                accent = Color(0xFF5B8C5A),
                tileCorrect = Color(0xFF5B8C5A),
                tilePresent = Color(0xFFC88A36),
                tileAbsent = Color(0xFF3D3834),
                keyDefault = Color(0xFF57504B),
                keyText = Color(0xFFF5F0EB),
                sideDecorPrimary = Color(0xFFC88A36).copy(alpha = 0.16f),
                sideDecorSecondary = Color(0xFF5B8C5A).copy(alpha = 0.16f),
            )
        } else {
            HmmmmPalette(
                isDark = false,
                background = Color(0xFFF4EFE6),
                surface = Color(0xFFFAF7F2),
                surfaceVariant = Color(0xFFE6DFD3),
                border = Color(0xFFC7BEB0),
                pendingBorder = Color(0xFF5C554C),
                textPrimary = Color(0xFF1C1917),
                textSecondary = Color(0xFF57534E),
                accent = Color(0xFF4A7C59),
                tileCorrect = Color(0xFF4A7C59),
                tilePresent = Color(0xFFB87D2B),
                tileAbsent = Color(0xFF78716C),
                keyDefault = Color(0xFFD6CEC0),
                keyText = Color(0xFF1C1917),
                sideDecorPrimary = Color(0xFFB87D2B).copy(alpha = 0.16f),
                sideDecorSecondary = Color(0xFF4A7C59).copy(alpha = 0.16f),
            )
        }
    }
}

val LocalHmmmmPalette = staticCompositionLocalOf {
    resolveHmmmmPalette(HmmmmThemeStyle.CLASSIC, darkMode = true)
}

@Composable
fun HmmmmAppTheme(
    style: HmmmmThemeStyle = HmmmmThemeStyle.CLASSIC,
    darkMode: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = resolveHmmmmPalette(style = style, darkMode = darkMode)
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