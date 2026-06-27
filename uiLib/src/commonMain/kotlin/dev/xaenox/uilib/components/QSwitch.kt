package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The design-system toggle. A stadium track that fills `accent` when on and `rule` when
 * off (easing between the two), with a `bg` thumb that slides across. Replaces Material's
 * Switch.
 */
@Composable
fun QSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = Quire.colors
    val motion = Quire.motion

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> c.ruleSoft
            checked -> c.accent
            else -> c.rule
        },
        animationSpec = motion.stateColorSpec,
        label = "qSwitchTrack",
    )
    // Travel = trackWidth(44) - thumb(20) - 2*padding(3) = 18dp.
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        label = "qSwitchThumb",
    )

    Box(
        modifier = modifier
            .size(width = 44.dp, height = 26.dp)
            .clip(Quire.shapes.pill)
            .background(trackColor)
            .qClickable(
                onClick = { onCheckedChange(!checked) },
                enabled = enabled,
                fade = false,
                haptic = QHapticType.Tap,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(start = 3.dp)
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (enabled) c.bg else c.inkMuted),
        )
    }
}

@Preview
@Composable
internal fun QSwitchPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QSwitch(checked = true, onCheckedChange = {})
                QSwitch(checked = false, onCheckedChange = {})
                QSwitch(checked = true, onCheckedChange = {}, enabled = false)
                QSwitch(checked = false, onCheckedChange = {}, enabled = false)
            }
        }
    }
}

@Preview
@Composable
internal fun QSwitchPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QSwitch(checked = true, onCheckedChange = {})
                QSwitch(checked = false, onCheckedChange = {})
                QSwitch(checked = true, onCheckedChange = {}, enabled = false)
            }
        }
    }
}
