package dev.xaenox.uilib.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconCross
import dev.xaenox.uilib.foundation.pressScale
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.utils.thenIfNotNull
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun QSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClear: (() -> Unit)? = null,
    leadingIcon: ImageVector = QIcons.Search,
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val filled = value.isNotEmpty()
    val c = Quire.colors

    val motion = Quire.motion
    val textColor = if (enabled) c.ink else c.inkMuted
    val bodyFontFamily = Quire.typography.body.fontFamily

    val targetBg = when {
        !enabled -> c.ruleSoft
        focused || filled -> c.bg
        else -> c.ruleSoft
    }
    val targetBorder = when {
        !enabled -> Color.Transparent
        focused -> c.accent
        filled -> c.edge
        else -> Color.Transparent
    }
    val targetIconTint = if (focused || filled) textColor else c.inkMuted
    // Focus/fill transitions ease instead of snapping.
    val bg by animateColorAsState(targetBg, motion.stateColorSpec, label = "qSearchBg")
    val borderColor by animateColorAsState(targetBorder, motion.stateColorSpec, label = "qSearchBorder")
    val iconTint by animateColorAsState(targetIconTint, motion.stateColorSpec, label = "qSearchIcon")
    val placeholderAlpha by animateFloatAsState(
        targetValue = if (filled) 0f else 1f,
        animationSpec = motion.revealSpec,
        label = "qSearchPlaceholder",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.xlg)
            .background(bg)
            .border(0.5.dp, borderColor, Quire.shapes.xlg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .alpha(if (enabled) 1f else 0.6f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp),
        )

        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                interactionSource = interactionSource,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cursorBrush = SolidColor(c.accent),
                textStyle = LocalTextStyle.current.copy(
                    color = textColor,
                    fontSize = 15.sp,
                    fontFamily = bodyFontFamily,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .thenIfNotNull(focusRequester) { focusRequester(it) },
            )
            // Placeholder fades out as the first character lands. A plain alpha fade
            // (not AnimatedVisibility) keeps the outer RowScope from hijacking overload
            // resolution; aligned to start.
            Text(
                text = placeholder,
                color = c.inkMuted,
                style = Quire.typography.body.copy(fontSize = 15.sp),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .alpha(placeholderAlpha),
            )
        }

        if (onClear != null) {
            val clearSource = remember { MutableInteractionSource() }
            // Clear affordance pops in/out with the filled state.
            AnimatedVisibility(
                visible = filled,
                enter = scaleIn(motion.revealSpec, initialScale = 0.6f) + fadeIn(motion.revealSpec),
                exit = scaleOut(motion.revealSpec, targetScale = 0.6f) + fadeOut(motion.revealSpec),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .pressScale(clearSource)
                        .clip(CircleShape)
                        .qClickable(
                            onClick = onClear,
                            haptic = QHapticType.Press,
                            interactionSource = clearSource,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = IconCross,
                        contentDescription = "clear",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(3.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
internal fun QSearchFieldPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QSearchField("", onValueChange = {}, placeholder = "Find a word")
                QSearchField(
                    "ephemeral",
                    onValueChange = {},
                    placeholder = "Find a word",
                    onClear = {})
                QSearchField(
                    "",
                    onValueChange = {},
                    placeholder = "Search disabled",
                    enabled = false
                )
            }
        }
    }
}

@Preview
@Composable
internal fun QSearchFieldPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QSearchField("", onValueChange = {}, placeholder = "Find a word")
                QSearchField(
                    "ephemeral",
                    onValueChange = {},
                    placeholder = "Find a word",
                    onClear = {})
                QSearchField(
                    "",
                    onValueChange = {},
                    placeholder = "Search disabled",
                    enabled = false
                )
            }
        }
    }
}
