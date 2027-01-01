package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import dev.xaenox.uilib.foundation.rememberQPressed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.foundation.pressScale
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuireColors
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class QButtonSize { Regular, Large }

enum class QButtonVariant { Primary, Secondary, Ghost, Icon, Danger }

@Composable
fun QButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QButtonVariant = QButtonVariant.Secondary,
    enabled: Boolean = true,
    loading: Boolean = false,
    size: QButtonSize = QButtonSize.Regular,
    leadingIcon: ImageVector? = null,
    iconDescription: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by rememberQPressed(interactionSource, enabled && !loading)
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()

    val target = quireButtonColors(Quire.colors, variant, enabled, pressed && !loading, hovered && !loading)
    val motion = Quire.motion
    // State colours ease between variants/states instead of snapping.
    val bg by animateColorAsState(target.bg, motion.stateColorSpec, label = "qButtonBg")
    val border by animateColorAsState(target.border, motion.stateColorSpec, label = "qButtonBorder")
    val fg by animateColorAsState(target.fg, motion.stateColorSpec, label = "qButtonFg")
    val ring by animateColorAsState(
        targetValue = if (focused) Quire.colors.accent else Color.Transparent,
        animationSpec = motion.stateColorSpec,
        label = "qButtonRing",
    )

    val shape = Quire.shapes.xlg
    val base = modifier
        .pressScale(interactionSource, enabled)
        .border(width = 2.dp, color = ring, shape = shape)
        .padding(4.dp) // reserve space for ring (2dp) + offset (2dp) always
        .clip(shape)
        .background(bg)
        .border(0.5.dp, border, shape)
        .qClickable(
            onClick = onClick,
            role = Role.Button,
            // Loading swallows taps without changing the button's colours.
            enabled = enabled && !loading,
            // The button conveys press via its own bg/border colours — no fade overlay.
            fade = false,
            haptic = QHapticType.Press,
            interactionSource = interactionSource,
        )

    if (variant == QButtonVariant.Icon) {
        Box(modifier = base.size(36.dp), contentAlignment = Alignment.Center) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = iconDescription,
                    tint = fg,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Row(content = content)
            }
        }
    } else {
        Row(
            modifier = base
                .heightIn(min = if (size == QButtonSize.Large) Quire.dimensions.largeButtonHeight else Quire.dimensions.buttonHeight)
                .padding(horizontal = Quire.spacing.s4, vertical = Quire.spacing.s2),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                QLoadingIndicator(size = Quire.spacing.s4, strokeWidth = Quire.spacing.s0, color = fg)
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = iconDescription,
                    tint = fg,
                    modifier = Modifier.size(Quire.spacing.s4),
                )
            }
            CompositionLocalProvider(LocalContentColor provides fg) {
                content()
            }
        }
    }
}

internal data class QButtonColors(val bg: Color, val fg: Color, val border: Color)

internal fun quireButtonColors(
    c: QuireColors,
    variant: QButtonVariant,
    enabled: Boolean,
    pressed: Boolean,
    hovered: Boolean,
): QButtonColors {
    if (!enabled) {

    // Transparent black interpolates through dark grey in Oklab. Keep the tint's
    // RGB at zero alpha so a press fades in/out without a darker intermediate fill.
    return when (variant) {
            QButtonVariant.Primary -> QButtonColors(c.rule, c.inkMuted, c.rule)
            else -> QButtonColors(c.ruleSoft.copy(alpha = 0f), c.inkMuted, c.ruleSoft)
        }
    }
    return when (variant) {
        QButtonVariant.Primary -> when {
            pressed -> QButtonColors(c.ink, c.bg, c.ink)
            hovered -> QButtonColors(c.accentMuted, c.bg, c.accentMuted)
            else -> QButtonColors(c.accent, c.bg, c.accent)
        }
        QButtonVariant.Secondary -> when {
            pressed -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            hovered -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            else -> QButtonColors(c.ruleSoft.copy(alpha = 0f), c.ink, c.edge)
        }
        QButtonVariant.Ghost -> when {
            pressed -> QButtonColors(c.rule, c.ink, Color.Transparent)
            hovered -> QButtonColors(c.ruleSoft, c.ink, Color.Transparent)
            else -> QButtonColors(c.rule.copy(alpha = 0f), c.ink, Color.Transparent)
        }
        QButtonVariant.Icon -> when {
            pressed -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            hovered -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            else -> QButtonColors(c.ruleSoft.copy(alpha = 0f), c.ink, c.edge)
        }
        QButtonVariant.Danger -> when {
            pressed -> QButtonColors(c.danger.copy(alpha = 0.85f), c.onDanger, c.danger)
            hovered -> QButtonColors(c.danger.copy(alpha = 0.92f), c.onDanger, c.danger)
            else -> QButtonColors(c.danger, c.onDanger, c.danger)
        }
    }
}

@Preview
@Composable
internal fun QButtonPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Variants") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QButton(onClick = {}, variant = QButtonVariant.Primary) {
                    Text("Save", style = Quire.typography.label)
                }
                QButton(onClick = {}) {
                    Text("Collection", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Ghost) {
                    Text("Share", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
            }
        }
        PreviewSection("Disabled") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
        }
        PreviewSection("With leading icon") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, leadingIcon = QIcons.Star) {
                Text("Saved", style = Quire.typography.label)
            }
        }
    }
}

@Preview
@Composable
internal fun QButtonPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Variants") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QButton(onClick = {}, variant = QButtonVariant.Primary) {
                    Text("Save", style = Quire.typography.label)
                }
                QButton(onClick = {}) {
                    Text("Collection", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Ghost) {
                    Text("Share", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
            }
        }
        PreviewSection("Disabled") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
        }
        PreviewSection("With leading icon") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, leadingIcon = QIcons.Star) {
                Text("Saved", style = Quire.typography.label)
            }
        }
    }
}
