package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QAudioVariant
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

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
