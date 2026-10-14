package dev.xaenox.uilib.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals

class QuireShapesTest {
    @Test
    fun fixed_corners_keep_their_dp_radius_as_surfaces_grow() {
        val shapes = QuireShapes()
        val corners = listOf(shapes.xs to 4f, shapes.sm to 6f, shapes.md to 10f, shapes.lg to 14f, shapes.xlg to 24f)
        for (density in listOf(1f, 2f, 3f)) {
            for (size in listOf(Size(100f, 60f), Size(600f, 400f))) {
                for ((shape, radius) in corners) {
                    assertEquals(radius * density, shape.topStart.toPx(size, Density(density)))
                }
            }
        }
    }

    @Test
    fun pill_tracks_the_short_side_but_sheet_has_only_fixed_top_corners() {
        val shapes = QuireShapes()
        assertEquals(20f, shapes.pill.topStart.toPx(Size(200f, 40f), Density(1f)))
        assertEquals(40f, shapes.pill.topStart.toPx(Size(200f, 80f), Density(1f)))
        assertEquals(28f, shapes.sheet.topStart.toPx(Size(600f, 400f), Density(2f)))
        assertEquals(0f, shapes.sheet.bottomStart.toPx(Size(600f, 400f), Density(2f)))
    }
}
