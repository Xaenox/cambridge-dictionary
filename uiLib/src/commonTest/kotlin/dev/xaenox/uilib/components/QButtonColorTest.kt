package dev.xaenox.uilib.components

import androidx.compose.animation.VectorConverter
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import dev.xaenox.uilib.theme.QuireColors
import dev.xaenox.uilib.theme.QuireMotion
import kotlin.test.Test
import kotlin.test.assertTrue

class QButtonColorTest {
    @Test
    fun should_not_flash_darker_than_both_states_when_google_button_is_pressed_or_released() {
        for (palette in listOf(QuireColors.Navy, QuireColors.Ink)) {
            val idle = quireButtonColors(palette, QButtonVariant.Secondary, true, false, false).bg
            val pressed = quireButtonColors(palette, QButtonVariant.Secondary, true, true, false).bg
            for ((start, end) in listOf(idle to pressed, pressed to idle)) {
                val animation = TargetBasedAnimation(QuireMotion().stateColorSpec, Color.VectorConverter(end.colorSpace), start, end)
                val darkestEndpoint = minOf(start.compositeOver(palette.bg).luminance(), end.compositeOver(palette.bg).luminance())
                for (millis in 0L..150L step 5) {
                    val luminance = animation.getValueFromNanos(millis * 1_000_000).compositeOver(palette.bg).luminance()
                    assertTrue(luminance >= darkestEndpoint - 0.005f,
                        "Dark flash at ${millis}ms: luminance=$luminance, darkest endpoint=$darkestEndpoint")
                }
            }
        }
    }
}
