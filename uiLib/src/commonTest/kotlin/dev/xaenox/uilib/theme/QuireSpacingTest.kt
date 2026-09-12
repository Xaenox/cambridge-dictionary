package dev.xaenox.uilib.theme

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class QuireSpacingTest {
    @Test
    fun defaults_match_quire_scale() {
        val s = QuireSpacing()
        assertEquals(2.dp, s.s0)
        assertEquals(4.dp, s.s1)
        assertEquals(8.dp, s.s2)
        assertEquals(12.dp, s.s3)
        assertEquals(16.dp, s.s4)
        assertEquals(20.dp, s.s5)
        assertEquals(24.dp, s.s6)
        assertEquals(32.dp, s.s7)
        assertEquals(48.dp, s.s8)
        assertEquals(64.dp, s.s9)
    }
}
