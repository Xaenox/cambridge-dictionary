package dev.xaenox.uilib.theme

import androidx.compose.animation.core.*
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/** Shared motion settings. Disabled motion resolves every finite transition to a snap. */
@Immutable
data class QuireMotion(
    val enabled: Boolean = true,
    val pressedScale: Float = 0.96f,
    val pressedRowScale: Float = 0.985f,
    val surfaceOverlayAlpha: Float = 0.6f,
    val minimumPressMillis: Long = 90,
    val rowClickFeedbackMillis: Long = 120,
    val enterDurationMillis: Int = 260,
    val staggerMillis: Int = 45,
    val audioPulseMillis: Int = 1400,
) {
    val pressInSpec: AnimationSpec<Float>
        get() = if (enabled) tween(90, easing = LinearEasing) else snap()
    val releaseSpec: AnimationSpec<Float>
        get() = if (enabled) spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium) else snap()
    val rowPressSpec: AnimationSpec<Float>
        get() = if (enabled) tween(90, easing = FastOutSlowInEasing) else snap()
    val rowReleaseSpec: AnimationSpec<Float>
        get() = if (enabled) tween(150, easing = FastOutSlowInEasing) else snap()
    val stateColorSpec: AnimationSpec<Color>
        get() = if (enabled) tween(150, easing = FastOutSlowInEasing) else snap()
    val stateFloatSpec: AnimationSpec<Float>
        get() = if (enabled) tween(150, easing = FastOutSlowInEasing) else snap()
    val stateDpSpec: AnimationSpec<Dp>
        get() = if (enabled) tween(150, easing = FastOutSlowInEasing) else snap()
    val emphasisSpec: AnimationSpec<Float>
        get() = if (enabled) spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow) else snap()
    val revealSpec: FiniteAnimationSpec<Float>
        get() = if (enabled) tween(180, easing = FastOutSlowInEasing) else snap()
    val offsetSpec: FiniteAnimationSpec<IntOffset>
        get() = if (enabled) tween(180, easing = FastOutSlowInEasing) else snap()
    val contentSizeSpec: FiniteAnimationSpec<IntSize>
        get() = if (enabled) tween(180, easing = FastOutSlowInEasing) else snap()
}

val LocalQuireMotion = staticCompositionLocalOf { QuireMotion() }
