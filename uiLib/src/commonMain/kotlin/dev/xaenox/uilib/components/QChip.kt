package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.pressScale
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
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
    val motion = Quire.motion

    val targetBg = if (selected) Quire.colors.accent else Color.Transparent
    val targetFg = when {
        !enabled -> Quire.colors.inkMuted
        selected -> Quire.colors.bg
        else -> Quire.colors.ink
    }
    val targetBorder = when {
        !enabled -> Quire.colors.ruleSoft
        selected -> Quire.colors.accent
        else -> Quire.colors.edge
    }
    // Selection fills/empties smoothly instead of snapping.
    val bg by animateColorAsState(targetBg, motion.stateColorSpec, label = "qChipBg")
    val fg by animateColorAsState(targetFg, motion.stateColorSpec, label = "qChipFg")
    val border by animateColorAsState(targetBorder, motion.stateColorSpec, label = "qChipBorder")

    // A small "pop" confirms a fresh selection. Skipped on first composition so chips
    // that load already-selected don't all bounce on screen entry.
    val pop = remember { Animatable(1f) }
    var initialComposition by remember { mutableStateOf(true) }
    LaunchedEffect(selected) {
        if (initialComposition) {
            initialComposition = false
            return@LaunchedEffect
        }
        if (selected && motion.enabled) {
            pop.animateTo(1.06f, motion.emphasisSpec)
            pop.animateTo(1f, motion.emphasisSpec)
        }
    }

    Text(
        text = text,
        color = fg,
        style = Quire.typography.bodyItalic.copy(
            fontSize = 13.5f.sp,
            fontStyle = FontStyle.Italic,
        ),
        modifier = modifier
            .pressScale(interactionSource, enabled)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
            .clip(Quire.shapes.pill)
            .background(bg)
            .border(0.5.dp, border, Quire.shapes.pill)
            .qClickable(
                onClick = onClick,
                enabled = enabled,
                haptic = QHapticType.Press,
                interactionSource = interactionSource,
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("momentary", onClick = {})
                QChip("passing", onClick = {})
                QChip("evanescent", onClick = {})
            }
        }
    }
}
