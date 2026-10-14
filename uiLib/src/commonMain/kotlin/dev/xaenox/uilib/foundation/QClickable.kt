package dev.xaenox.uilib.foundation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import dev.xaenox.uilib.haptics.LocalQHaptics
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.utils.thenIf
import dev.xaenox.uilib.utils.thenIfNotNull

/**
 * Press-driven down-scale ("iOS button press"). Apply at the **root** of a component so
 * the whole visual — background, border and content — scales together; a draw-only
 * [QPressIndication] cannot wrap modifiers applied before it.
 *
 * Share [interactionSource] with the component's `clickable`/[qClickable] so press state
 * stays in sync. Timing is asymmetric per [Quire.motion]: fast in, soft out.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float? = null,
): Modifier = composed {
    val motion = Quire.motion
    val pressed by rememberQPressed(interactionSource, enabled)
    val active = enabled && motion.enabled && pressed
    val scale by animateFloatAsState(
        targetValue = if (active) (pressedScale ?: motion.pressedScale) else 1f,
        animationSpec = if (active) motion.pressInSpec else motion.releaseSpec,
        label = "qPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Canonical clickable for the design system: clips an optional [shape], applies the
 * themed fade indication ([fade]) and/or a press [scaleOnPress], fires a [haptic] on
 * a completed click, and wires the click.
 *
 * - [fade] = true uses the theme default ([LocalIndication], a [QPressIndication]).
 *   Set false for components that already convey press via their own colour changes.
 * - [scaleOnPress] prepends [pressScale]; correct when this modifier wraps the whole
 *   element. Components that apply their own `background`/`border` outside `qClickable`
 *   should instead call [pressScale] at their root and leave this false.
 * - [haptic] = null disables haptic feedback.
 * - [clickFeedbackMillis] replays a confirmed row press before its action. It is opt-in,
 *   cancels with the UI owner or disabled state, and becomes zero when motion is disabled.
 */
fun Modifier.qClickable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape? = null,
    role: Role? = null,
    scaleOnPress: Boolean = false,
    fade: Boolean = true,
    haptic: QHapticType? = QHapticType.Tap,
    pressedScale: Float? = null,
    interactionSource: MutableInteractionSource? = null,
    clickFeedbackMillis: Long = 0,
): Modifier = composed {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val haptics = LocalQHaptics.current
    val indication = if (fade) LocalIndication.current else null
    val scope = rememberCoroutineScope()
    val feedback = remember(source, scope) { QClickFeedback(scope, source) }
    val latestEnabled by rememberUpdatedState(enabled)
    val feedbackMillis = if (Quire.motion.enabled) clickFeedbackMillis else 0
    LaunchedEffect(enabled) { if (!enabled) feedback.cancel() }

    this
        .thenIf(scaleOnPress) { pressScale(source, enabled, pressedScale) }
        .thenIfNotNull(shape) { clip(it) }
        .clickable(
            interactionSource = source,
            indication = indication,
            enabled = enabled,
            role = role,
            onClick = {
                if (!feedback.isPending) {
                    if (haptic != null) haptics.perform(haptic)
                    val confirmedClick = onClick
                    feedback.click(feedbackMillis) { if (latestEnabled) confirmedClick() }
                }
            },
        )
}
