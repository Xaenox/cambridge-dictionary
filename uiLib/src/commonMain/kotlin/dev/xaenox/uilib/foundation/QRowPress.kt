package dev.xaenox.uilib.foundation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.xaenox.uilib.theme.Quire

/** One non-overshooting phase drives both the row scale and its arrow. */
@Composable
fun rememberQRowPressProgress(source: InteractionSource): State<Float> {
    val pressed by rememberQPressed(source)
    val motion = Quire.motion
    return animateFloatAsState(
        targetValue = if (pressed && motion.enabled) 1f else 0f,
        animationSpec = if (pressed) motion.rowPressSpec else motion.rowReleaseSpec,
        label = "qRowPress",
    )
}

/** Anchor at the trailing edge so shrinking does not pull the arrow against its travel. */
fun Modifier.rowPressScale(progress: Float): Modifier = composed {
    val scale = 1f - (1f - Quire.motion.pressedRowScale) * progress
    val pivot = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 0f else 1f
    graphicsLayer {
        transformOrigin = TransformOrigin(pivot, 0.5f)
        scaleX = scale
        scaleY = scale
    }
}
