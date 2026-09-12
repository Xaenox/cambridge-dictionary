package dev.xaenox.uilib.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import kotlinx.coroutines.delay

/**
 * One-shot entrance: fades + scales (and optionally rises) the element in the first time
 * it enters composition. Used by display components (badges, forms rows) behind an opt-in
 * flag so existing call sites and list scrolling stay unaffected.
 *
 * Honours `QuireMotion.enabled`; when motion is off (or [enabled] is false) the element
 * is shown immediately with no animation. Pass a non-zero [delayMillis] to stagger a
 * group (e.g. successive rows).
 */
fun Modifier.qEntrance(
    enabled: Boolean = true,
    delayMillis: Int = 0,
    rise: Dp = 0.dp,
): Modifier = composed {
    val motion = Quire.motion
    if (!enabled || !motion.enabled) return@composed this

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(1f, tween(motion.enterDurationMillis, easing = FastOutSlowInEasing))
    }

    graphicsLayer {
        val p = progress.value
        alpha = p
        val scale = 0.94f + 0.06f * p
        scaleX = scale
        scaleY = scale
        if (rise != 0.dp) translationY = (1f - p) * rise.toPx()
    }
}
