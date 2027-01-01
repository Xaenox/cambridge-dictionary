package dev.xaenox.uilib.components

import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The design system's circular progress spinner. Centralises the accent tint and stroke so
 * every standalone loading state in the app reads consistently. For in-button loading use
 * [QButton]'s `loading` flag instead.
 */
@Composable
fun QLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = Quire.colors.accent,
) {
    if (!Quire.motion.enabled) {
        // Keep an indeterminate semantic state without continuous movement.
        androidx.compose.foundation.Canvas(modifier = modifier.size(size).progressSemantics()) {
            drawArc(color, startAngle = -90f, sweepAngle = 270f, useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth.toPx()))
        }
        return
    }
    CircularProgressIndicator(
        modifier = modifier.size(size),
        strokeWidth = strokeWidth,
        color = color,
    )
}

@Preview
@Composable
internal fun QLoadingIndicatorPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Sizes") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QLoadingIndicator(size = 20.dp, strokeWidth = 2.dp)
                QLoadingIndicator()
                QLoadingIndicator(size = 48.dp, strokeWidth = 4.dp)
            }
        }
    }
}

@Preview
@Composable
internal fun QLoadingIndicatorPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Sizes") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QLoadingIndicator(size = 20.dp, strokeWidth = 2.dp)
                QLoadingIndicator()
                QLoadingIndicator(size = 48.dp, strokeWidth = 4.dp)
            }
        }
    }
}
