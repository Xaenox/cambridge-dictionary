package dev.xaenox.uilib.components

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType

/**
 * Press-feedback presets for common clickable patterns.
 *
 * Historically these wrapped Material ripple; they now route through [qClickable], so
 * callers get the design-system press feedback — a themed fade overlay, an iOS-style
 * down-scale on pressable controls, and haptics — without any call-site changes.
 *
 * [RippleType] is retained for source compatibility; it now selects feedback style:
 * scale + haptic for control-like types, fade-only for surface-like types.
 */

@Deprecated(
    "Material ripple is no longer used by the design system. Use Modifier.qClickable / " +
        "the *Clickable presets, which apply QPressIndication.",
)
object RippleEffects {

    @Composable
    fun primaryRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.primary,
    ): Indication = ripple(bounded = bounded, radius = radius, color = color.copy(alpha = 0.12f))

    @Composable
    fun secondaryRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.onSurface,
    ): Indication = ripple(bounded = bounded, radius = radius, color = color.copy(alpha = 0.08f))

    @Composable
    fun subtleRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.onSurface,
    ): Indication = ripple(bounded = bounded, radius = radius, color = color.copy(alpha = 0.05f))

    @Composable
    fun iconRipple(
        bounded: Boolean = false,
        radius: Dp = 24.dp,
        color: Color = MaterialTheme.colorScheme.onSurface,
    ): Indication = ripple(bounded = bounded, radius = radius, color = color.copy(alpha = 0.1f))

    @Composable
    fun navigationRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.primary,
    ): Indication = ripple(bounded = bounded, radius = radius, color = color.copy(alpha = 0.1f))
}

/**
 * Clickable with design-system press feedback. Now backed by [qClickable].
 *
 * Scaling is applied only for control-like [RippleType]s (Primary/Secondary/Icon); since
 * `qClickable` prepends the scale to the modifier it receives, an external `background`
 * applied before this call won't scale with it — for such components prefer building the
 * interaction directly with `Modifier.pressScale` + `qClickable`.
 */
fun Modifier.enhancedClickable(
    onClick: () -> Unit,
    rippleType: RippleType = RippleType.Secondary,
    shape: Shape? = null,
    enabled: Boolean = true,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier {
    val scaled = when (rippleType) {
        RippleType.Primary, RippleType.Secondary, RippleType.Icon -> true
        RippleType.Subtle, RippleType.Navigation -> false
    }
    return qClickable(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        role = role,
        scaleOnPress = scaled,
        fade = true,
        haptic = if (scaled) QHapticType.Press else QHapticType.Tap,
        interactionSource = interactionSource,
    )
}

/**
 * Predefined feedback types for different use cases.
 */
enum class RippleType {
    Primary, // Main buttons, primary actions
    Secondary, // Secondary buttons, general clickable items
    Subtle, // List items, cards, subtle interactions
    Icon, // Icon buttons, clickable icons
    Navigation, // Navigation items, tabs
}

/** Primary button style clickable. */
fun Modifier.primaryClickable(
    shape: Shape = RoundedCornerShape(8.dp),
    enabled: Boolean = true,
    onClick: () -> Unit,
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Primary,
    shape = shape,
    enabled = enabled,
    role = Role.Button,
)

/** List item style clickable. */
fun Modifier.listItemClickable(
    shape: Shape = RoundedCornerShape(12.dp),
    enabled: Boolean = true,
    onClick: () -> Unit,
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Subtle,
    shape = shape,
    enabled = enabled,
)

/** Card style clickable. */
fun Modifier.cardClickable(
    shape: Shape = RoundedCornerShape(16.dp),
    enabled: Boolean = true,
    onClick: () -> Unit,
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Subtle,
    shape = shape,
    enabled = enabled,
    role = Role.Button,
)

/** Icon button style clickable. */
fun Modifier.iconButtonClickable(
    shape: Shape = RoundedCornerShape(50),
    enabled: Boolean = true,
    onClick: () -> Unit,
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Icon,
    shape = shape,
    enabled = enabled,
    role = Role.Button,
)

/** Navigation item style clickable. */
fun Modifier.navigationClickable(
    shape: Shape = RoundedCornerShape(12.dp),
    enabled: Boolean = true,
    onClick: () -> Unit,
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Navigation,
    shape = shape,
    enabled = enabled,
    role = Role.Tab,
)
