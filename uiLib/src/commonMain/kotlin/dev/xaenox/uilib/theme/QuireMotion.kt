package dev.xaenox.uilib.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Motion tokens for the design system.
 *
 * Press feedback uses asymmetric timing on purpose: a fast, linear press-in followed by
 * a softer, slightly bouncy release reads as a "physical button" — the iOS feel we're
 * after. The remaining tokens cover *state* transitions (colour/tint/border that would
 * otherwise snap), *emphasis* motion (rotation, selection "pop"), content *reveal*
 * (elements that appear/disappear), and one-shot *entrances* for display components.
 *
 * Tuning the whole app's motion should only require editing values here.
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
    /** Colour / tint / border state changes (hover, selected, focused, open). */
    val stateColorSpec: AnimationSpec<Color> = tween(durationMillis = 150, easing = FastOutSlowInEasing),
    /** Float counterpart of [stateColorSpec] for tints driven via alpha, offsets, etc. */
    val stateFloatSpec: AnimationSpec<Float> = tween(durationMillis = 150, easing = FastOutSlowInEasing),
    /** Expressive motion: chevron rotation, selection "pop", press nudges. */
    val emphasisSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow,
    ),
    /** Content that appears/disappears in place (clear button, accordion examples). */
    val revealSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 180, easing = FastOutSlowInEasing),
    /** One-shot entrance for display components (badges, forms rows). */
    val enterDurationMillis: Int = 260,
    /** Per-item delay for staggered entrances (e.g. forms list rows). */
    val staggerMillis: Int = 45,
    /** Global off-switch — hook for a future reduce-motion integration. */
    val enabled: Boolean = true,
)

val LocalQuireMotion = staticCompositionLocalOf { QuireMotion() }
