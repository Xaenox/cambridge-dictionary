package components

import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Enhanced ripple effect configurations for different UI components
 */
object RippleEffects {

    /**
     * Primary ripple for main interactive elements like buttons
     */
    @Composable
    fun primaryRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.primary
    ): Indication {
        return ripple(
            bounded = bounded,
            radius = radius,
            color = color.copy(alpha = 0.12f)
        )
    }

    /**
     * Secondary ripple for secondary interactive elements
     */
    @Composable
    fun secondaryRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.onSurface
    ): Indication {
        return ripple(
            bounded = bounded,
            radius = radius,
            color = color.copy(alpha = 0.08f)
        )
    }

    /**
     * Subtle ripple for list items and cards
     */
    @Composable
    fun subtleRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.onSurface
    ): Indication {
        return ripple(
            bounded = bounded,
            radius = radius,
            color = color.copy(alpha = 0.05f)
        )
    }

    /**
     * Icon ripple for icon buttons and clickable icons
     */
    @Composable
    fun iconRipple(
        bounded: Boolean = false,
        radius: Dp = 24.dp,
        color: Color = MaterialTheme.colorScheme.onSurface
    ): Indication {
        return ripple(
            bounded = bounded,
            radius = radius,
            color = color.copy(alpha = 0.1f)
        )
    }

    /**
     * Navigation ripple for navigation items
     */
    @Composable
    fun navigationRipple(
        bounded: Boolean = true,
        radius: Dp = Dp.Unspecified,
        color: Color = MaterialTheme.colorScheme.primary
    ): Indication {
        return ripple(
            bounded = bounded,
            radius = radius,
            color = color.copy(alpha = 0.1f)
        )
    }
}

/**
 * Enhanced clickable modifier with beautiful ripple effects
 */
fun Modifier.enhancedClickable(
    onClick: () -> Unit,
    rippleType: RippleType = RippleType.Secondary,
    shape: Shape? = null,
    enabled: Boolean = true,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null
) = composed {
    val finalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val indication = when (rippleType) {
        RippleType.Primary -> RippleEffects.primaryRipple()
        RippleType.Secondary -> RippleEffects.secondaryRipple()
        RippleType.Subtle -> RippleEffects.subtleRipple()
        RippleType.Icon -> RippleEffects.iconRipple()
        RippleType.Navigation -> RippleEffects.navigationRipple()
    }

    val modifier = if (shape != null) {
        this.clip(shape)
    } else {
        this
    }

    modifier.clickable(
        interactionSource = finalInteractionSource,
        indication = indication,
        enabled = enabled,
        role = role,
        onClick = onClick
    )
}

/**
 * Predefined ripple types for different use cases
 */
enum class RippleType {
    Primary,    // Main buttons, primary actions
    Secondary,  // Secondary buttons, general clickable items
    Subtle,     // List items, cards, subtle interactions
    Icon,       // Icon buttons, clickable icons
    Navigation  // Navigation items, tabs
}

/**
 * Enhanced ripple configuration for modern Material 3 design
 * Material 3 ripples are now handled automatically via the theme
 */

/**
 * Extension functions for common clickable patterns
 */

/**
 * Primary button style clickable
 */
fun Modifier.primaryClickable(
    shape: Shape = RoundedCornerShape(8.dp),
    enabled: Boolean = true,
    onClick: () -> Unit
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Primary,
    shape = shape,
    enabled = enabled,
    role = Role.Button
)

/**
 * List item style clickable
 */
fun Modifier.listItemClickable(
    shape: Shape = RoundedCornerShape(12.dp),
    enabled: Boolean = true,
    onClick: () -> Unit
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Subtle,
    shape = shape,
    enabled = enabled
)

/**
 * Card style clickable
 */
fun Modifier.cardClickable(
    shape: Shape = RoundedCornerShape(16.dp),
    enabled: Boolean = true,
    onClick: () -> Unit
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Subtle,
    shape = shape,
    enabled = enabled,
    role = Role.Button
)

/**
 * Icon button style clickable
 */
fun Modifier.iconButtonClickable(
    shape: Shape = RoundedCornerShape(50),
    enabled: Boolean = true,
    onClick: () -> Unit
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Icon,
    shape = shape,
    enabled = enabled,
    role = Role.Button
)

/**
 * Navigation item style clickable
 */
fun Modifier.navigationClickable(
    shape: Shape = RoundedCornerShape(12.dp),
    enabled: Boolean = true,
    onClick: () -> Unit
) = enhancedClickable(
    onClick = onClick,
    rippleType = RippleType.Navigation,
    shape = shape,
    enabled = enabled,
    role = Role.Tab
)

@Composable
fun Modifier.clickableWithoutRipple(
    interactionSource: MutableInteractionSource? = remember { MutableInteractionSource() },
    indication: Indication? = null,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: Role? = null,
    onClick: () -> Unit
) = this.clickable(
    interactionSource = interactionSource,
    indication = indication,
    enabled = enabled,
    onClickLabel = onClickLabel,
    role = role,
    onClick = onClick
)