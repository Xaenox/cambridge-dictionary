package components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

object Theme {
    val surfaceBase: Color = Color(0xFFF9FAFD)
    val surfaceOnBase: Color = Color(0xFFF3F8FF)
    val surfaceAdditional: Color = Color(0xFFD9DFE8)
    val surfaceOnAccent: Color = Color(0xFF797E86)
    val surfaceAccent: Color = Color(0xFF14223E)
}

fun Color.distortion() = this.copy(alpha = 0.5f)
fun Color.disabled() = this.copy(alpha = 0.3f)

fun Modifier.themeBackground() = this.background(Theme.surfaceBase)