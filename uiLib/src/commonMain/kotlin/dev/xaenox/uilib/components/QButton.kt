package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class QButtonVariant { Primary, Secondary, Ghost, Icon, Danger }

@Composable
fun QButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QButtonVariant = QButtonVariant.Secondary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()

    val target = quireButtonColors(variant, enabled, pressed, hovered)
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
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Row(content = content)
            }
        }
    } else {
        Row(
            modifier = base.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = fg,
                )
            } else {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(16.dp),
                    )
                }
                CompositionLocalProvider(
                    LocalContentColor provides fg,
                ) {
                    content()
                }
            }
        }
    }
}

private data class QButtonColors(val bg: Color, val fg: Color, val border: Color)

@Composable
private fun quireButtonColors(
    variant: QButtonVariant,
    enabled: Boolean,
    pressed: Boolean,
    hovered: Boolean,
): QButtonColors {
    val c = Quire.colors
    if (!enabled) {
        return when (variant) {
            QButtonVariant.Primary -> QButtonColors(c.rule, c.inkMuted, c.rule)
            else -> QButtonColors(Color.Transparent, c.inkMuted, c.ruleSoft)
        }
    }
    return when (variant) {
        QButtonVariant.Primary -> when {
            pressed -> QButtonColors(c.ink, c.bg, c.ink)
            hovered -> QButtonColors(c.accentMuted, c.bg, c.accentMuted)
            else -> QButtonColors(c.accent, c.bg, c.accent)
        }
        QButtonVariant.Secondary -> when {
            pressed -> QButtonColors(c.rule, c.ink, c.edge)
            hovered -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            else -> QButtonColors(Color.Transparent, c.ink, c.edge)
        }
        QButtonVariant.Ghost -> when {
            pressed -> QButtonColors(c.rule, c.ink, Color.Transparent)
            hovered -> QButtonColors(c.ruleSoft, c.ink, Color.Transparent)
            else -> QButtonColors(Color.Transparent, c.ink, Color.Transparent)
        }
        QButtonVariant.Icon -> when {
            pressed -> QButtonColors(c.rule, c.ink, c.edge)
            hovered -> QButtonColors(c.ruleSoft, c.ink, c.edge)
            else -> QButtonColors(Color.Transparent, c.ink, c.edge)
        }
        QButtonVariant.Danger -> {
            // Destructive actions use the themed Material error colour (Quire has no
            // dedicated danger token yet).
            val error = MaterialTheme.colorScheme.error
            val onError = MaterialTheme.colorScheme.onError
            when {
                pressed -> QButtonColors(error.copy(alpha = 0.85f), onError, error)
                hovered -> QButtonColors(error.copy(alpha = 0.92f), onError, error)
                else -> QButtonColors(error, onError, error)
            }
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
