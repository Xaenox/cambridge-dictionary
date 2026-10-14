package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The design-system single-line/multi-line form input. Mirrors [QSearchField]'s styling
 * (soft-fill rest, focused border in `accent`) but is generic: optional caps [label] above,
 * [placeholder], inline [errorText], keyboard and visual-transformation hooks for emails,
 * passwords, etc. Use [QSearchField] for search affordances and this for form fields.
 */
@Composable
fun QTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorText: String? = null,
    singleLine: Boolean = true,
    minimumInputHeight: Dp = Quire.spacing.s6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val c = Quire.colors
    val motion = Quire.motion
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val errorColor = c.danger

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> errorColor
            focused -> c.accent
            else -> Color.Transparent
        },
        animationSpec = motion.stateColorSpec,
        label = "qTextFieldBorder",
    )
    val bg by animateColorAsState(
        targetValue = if (focused) c.bg else c.ruleSoft,
        animationSpec = motion.stateColorSpec,
        label = "qTextFieldBg",
    )

    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = Quire.typography.caps,
                color = c.inkMuted,
                modifier = Modifier.padding(bottom = 6.dp, start = 2.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(Quire.shapes.xlg)
                .background(bg)
                .border(0.5.dp, borderColor, Quire.shapes.xlg)
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .alpha(if (enabled) 1f else 0.6f),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                interactionSource = interactionSource,
                singleLine = singleLine,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                cursorBrush = SolidColor(c.accent),
                textStyle = LocalTextStyle.current.copy(
                    color = if (enabled) c.ink else c.inkMuted,
                    fontSize = 15.sp,
                    fontFamily = Quire.typography.body.fontFamily,
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = minimumInputHeight),
            )
            if (value.isEmpty() && placeholder != null) {
                Text(
                    text = placeholder,
                    color = c.inkMuted,
                    style = Quire.typography.body.copy(fontSize = 15.sp),
                )
            }
        }
        if (errorText != null) {
            Text(
                text = errorText,
                color = errorColor,
                style = Quire.typography.label,
                modifier = Modifier.padding(start = 14.dp, top = 4.dp),
            )
        }
    }
}

@Preview
@Composable
internal fun QTextFieldPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Form fields") {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                QTextField("", {}, label = "Email", placeholder = "you@example.com")
                QTextField("ephemeral@quire.app", {}, label = "Email")
                QTextField("bad", {}, label = "Password", isError = true, errorText = "Too short")
            }
        }
    }
}

@Preview
@Composable
internal fun QTextFieldPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Form fields") {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                QTextField("", {}, label = "Email", placeholder = "you@example.com")
                QTextField("ephemeral@quire.app", {}, label = "Email")
            }
        }
    }
}
