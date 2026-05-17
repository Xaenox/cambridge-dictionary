package dev.xaenox.uilib.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.test.Test
import kotlin.test.assertEquals

class QuireShapesTest {
    @Test
    fun default_radii_match_quire_scale() {
        val s = QuireShapes()
        assertEquals(RoundedCornerShape(4), s.xs)
        assertEquals(RoundedCornerShape(6), s.sm)
        assertEquals(RoundedCornerShape(10), s.md)
        assertEquals(RoundedCornerShape(14), s.lg)
        assertEquals(RoundedCornerShape(50), s.pill)
    }
}
