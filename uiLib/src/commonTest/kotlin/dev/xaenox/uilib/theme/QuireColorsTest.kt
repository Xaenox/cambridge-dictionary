package dev.xaenox.uilib.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuireColorsTest {
    @Test
    fun navy_matches_reference_palette() {
        val c = QuireColors.Navy
        assertEquals(Color(0xFFF7F8FA), c.bg)
        assertEquals(Color(0xFF0A0E1A), c.ink)
        assertEquals(Color(0xFF14233D), c.inkSecondary)
        assertEquals(Color(0xFF54627A), c.inkMuted)
        assertEquals(Color(0xFFC9D0DB), c.rule)
        assertEquals(Color(0xFFE2E6EC), c.ruleSoft)
        assertEquals(Color(0xFFBAC2CE), c.edge)
        assertEquals(Color(0xFF0F2547), c.accent)
        assertEquals(Color(0xFF1C3963), c.accentMuted)
        assertFalse(c.isDark)
    }

    @Test
    fun ink_matches_reference_palette() {
        val c = QuireColors.Ink
        assertEquals(Color(0xFF1A1814), c.bg)
        assertEquals(Color(0xFFF2EFE5), c.ink)
        assertEquals(Color(0xFFB5AC95), c.inkSecondary)
        assertEquals(Color(0xFF7A7264), c.inkMuted)
        assertEquals(Color(0xFF3A3528), c.rule)
        assertEquals(Color(0xFF2A261C), c.ruleSoft)
        assertEquals(Color(0xFF3A3528), c.edge)
        assertEquals(Color(0xFFD6A370), c.accent)
        assertEquals(Color(0xFFE8BC8A), c.accentMuted)
        assertTrue(c.isDark)
    }

    @Test
    fun palette_enum_resolves_to_colors() {
        assertEquals(QuireColors.Navy, QuirePalette.Navy.colors)
        assertEquals(QuireColors.Ink, QuirePalette.Ink.colors)
    }
}
