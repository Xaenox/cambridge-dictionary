package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun QChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg = when {
        selected -> Quire.colors.accent
        else -> Color.Transparent
    }
    val fg = when {
        !enabled -> Quire.colors.inkMuted
        selected -> Quire.colors.bg
        else -> Quire.colors.ink
    }
    val border = when {
        !enabled -> Quire.colors.ruleSoft
        selected -> Quire.colors.accent
        else -> Quire.colors.edge
    }
    val hoverColor = Quire.colors.ruleSoft.copy(alpha = 0.6f)
    val pressedColor = Quire.colors.rule.copy(alpha = 0.6f)

    Text(
        text = text,
        color = fg,
        style = Quire.typography.bodyItalic.copy(
            fontSize = 13.5f.sp,
            fontStyle = FontStyle.Italic,
        ),
        modifier = modifier
            .clip(Quire.shapes.pill)
            .background(bg)
            .border(0.5.dp, border, Quire.shapes.pill)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = QFlatIndication(
                    hoverColor = hoverColor,
                    pressedColor = pressedColor,
                ),
                onClick = onClick,
            )
            .padding(horizontal = 11.dp, vertical = 5.dp),
    )
}

@Preview
@Composable
internal fun QChipPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {})
                QChip("transient", onClick = {}, selected = true)
                QChip("transient", onClick = {}, enabled = false)
            }
        }
        PreviewSection("Group") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("momentary", onClick = {})
                QChip("passing", onClick = {})
                QChip("evanescent", onClick = {})
            }
        }
    }
}

@Preview
@Composable
internal fun QChipPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {})
                QChip("transient", onClick = {}, selected = true)
                QChip("transient", onClick = {}, enabled = false)
            }
        }
        PreviewSection("Group") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("momentary", onClick = {})
                QChip("passing", onClick = {})
                QChip("evanescent", onClick = {})
            }
        }
    }
}
