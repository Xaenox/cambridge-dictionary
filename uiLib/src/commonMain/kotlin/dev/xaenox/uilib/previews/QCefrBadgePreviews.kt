package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QCefrBadge
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QCefrBadgePreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("CEFR levels") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { QCefrBadge(it) }
            }
        }
    }
}

@Preview
@Composable
internal fun QCefrBadgePreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("CEFR levels") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { QCefrBadge(it) }
            }
        }
    }
}
