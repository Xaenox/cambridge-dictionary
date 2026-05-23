package dev.xaenox.uilib.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Motion tokens for press feedback (scale + fade overlay).
 *
 * Asymmetric timing is intentional: a fast, linear press-in followed by a softer,
 * slightly bouncy release reads as a "physical button" — the iOS feel we're after.
 *
 * Tuning the whole app's press response should only require editing values here.
 */
@Immutable
data class QuireMotion(
    /** Down-scale factor applied to pressable controls (buttons, chips, icons). */
    val pressedScale: Float = 0.96f,
    /** Alpha multiplier for the surface fade overlay (lists, cards, raw clickables). */
    val surfaceOverlayAlpha: Float = 0.6f,
    /** Fast, snappy press-in. */
    val pressInSpec: AnimationSpec<Float> = tween(durationMillis = 90, easing = LinearEasing),
    /** Soft, springy release. */
    val releaseSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    ),
    /** Global off-switch — hook for a future reduce-motion integration. */
    val enabled: Boolean = true,
)

val LocalQuireMotion = staticCompositionLocalOf { QuireMotion() }
