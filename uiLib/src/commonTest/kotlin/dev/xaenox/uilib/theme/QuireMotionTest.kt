package dev.xaenox.uilib.theme

import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QuireMotionTest {
    @Test
    fun disabling_a_copied_theme_removes_transition_time() {
        val enabled = QuireMotion()
        val disabled = enabled.copy(enabled = false)
        assertTrue(TargetBasedAnimation(enabled.pressInSpec, Float.VectorConverter, 1f, 0.96f).durationNanos > 0)
        for (spec in listOf(disabled.pressInSpec, disabled.releaseSpec, disabled.stateFloatSpec, disabled.emphasisSpec, disabled.revealSpec)) {
            val transition = TargetBasedAnimation(spec, Float.VectorConverter, 1f, 0.96f)
            assertEquals(0L, transition.durationNanos)
            assertEquals(0.96f, transition.getValueFromNanos(0))
        }
    }
}
