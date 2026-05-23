package dev.xaenox.uilib.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.foundation.pressScale
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class QAudioVariant { Primary, Secondary }

@Composable
fun QAudioButton(
    playing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: QAudioVariant = QAudioVariant.Secondary,
    enabled: Boolean = true,
) {
    val c = Quire.colors
    val interactionSource = remember { MutableInteractionSource() }
    val bg = if (variant == QAudioVariant.Primary || playing) c.accent else Color.Transparent
    val borderColor = if (variant == QAudioVariant.Primary || playing) c.accent else c.edge
    val iconTint = when {
        !enabled -> c.inkMuted
        variant == QAudioVariant.Primary || playing -> c.bg
        else -> c.inkSecondary
    }

    val infinite = rememberInfiniteTransition(label = "audio-pulse")
    val pulseRadius by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (playing && enabled) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = if (playing && enabled) 0.4f else 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse-alpha",
    )

    val accentColor = c.accent
    Box(
        modifier = modifier
            .size((28 + 20).dp)            // hit area + room for pulse halo
            .drawBehind {
                if (playing && enabled) {
                    drawCircle(
                        color = accentColor.copy(alpha = pulseAlpha),
                        radius = (14.dp.toPx()) + pulseRadius * density,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .pressScale(interactionSource, enabled)
                .clip(CircleShape)
                .background(bg)
                .border(if (variant == QAudioVariant.Primary || playing) 0.dp else 0.75.dp, borderColor, CircleShape)
                .qClickable(
                    onClick = onClick,
                    enabled = enabled,
                    haptic = QHapticType.Press,
                    interactionSource = interactionSource,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = QIcons.Speaker,
                contentDescription = if (playing) "pause" else "play",
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Preview
@Composable
internal fun QAudioButtonPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = false, onClick = {})
                QAudioButton(playing = false, onClick = {}, enabled = false)
            }
        }
    }
}

@Preview
@Composable
internal fun QAudioButtonPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
                QAudioButton(playing = false, onClick = {})
                QAudioButton(playing = false, onClick = {}, enabled = false)
            }
        }
    }
}
