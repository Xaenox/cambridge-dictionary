package dev.xaenox.uilib.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Determinate linear progress, design-system styled: a pill track that fills `accent` to
 * [progress] (0..1), easing as the value changes. Replaces Material's LinearProgressIndicator.
 */
@Composable
fun QProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    trackColor: Color = Quire.colors.ruleSoft,
    color: Color = Quire.colors.accent,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = Quire.motion.stateFloatSpec,
        label = "qProgressBar",
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(Quire.shapes.pill)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(Quire.shapes.pill)
                .background(color),
        )
    }
}

@Preview
@Composable
internal fun QProgressBarPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Progress") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QProgressBar(progress = 0.15f, modifier = Modifier.fillMaxWidth())
                QProgressBar(progress = 0.5f, modifier = Modifier.fillMaxWidth())
                QProgressBar(progress = 0.85f, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview
@Composable
internal fun QProgressBarPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Progress") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QProgressBar(progress = 0.3f, modifier = Modifier.fillMaxWidth())
                QProgressBar(progress = 0.7f, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
