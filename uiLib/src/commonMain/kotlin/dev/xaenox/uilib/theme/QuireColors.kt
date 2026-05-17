package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class QuireColors(
    val bg: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val rule: Color,
    val ruleSoft: Color,
    val edge: Color,
    val accent: Color,
    val accentMuted: Color,
    val isDark: Boolean,
) {
    companion object {
        val Navy = QuireColors(
            bg = Color(0xFFF7F8FA),
            ink = Color(0xFF0A0E1A),
            inkSecondary = Color(0xFF14233D),
            inkMuted = Color(0xFF54627A),
            rule = Color(0xFFC9D0DB),
            ruleSoft = Color(0xFFE2E6EC),
            edge = Color(0xFFBAC2CE),
            accent = Color(0xFF0F2547),
            accentMuted = Color(0xFF1C3963),
            isDark = false,
        )

        val Ink = QuireColors(
            bg = Color(0xFF1A1814),
            ink = Color(0xFFF2EFE5),
            inkSecondary = Color(0xFFB5AC95),
            inkMuted = Color(0xFF7A7264),
            rule = Color(0xFF3A3528),
            ruleSoft = Color(0xFF2A261C),
            edge = Color(0xFF3A3528),
            accent = Color(0xFFD6A370),
            accentMuted = Color(0xFFE8BC8A),
            isDark = true,
        )
    }
}

val LocalQuireColors = staticCompositionLocalOf { QuireColors.Navy }
