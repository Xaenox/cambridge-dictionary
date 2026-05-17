package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QContentTag
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QContentTagPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Content tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("literary", "biology", "archaic", "archival").forEach { QContentTag(it) }
            }
        }
    }
}

@Preview
@Composable
internal fun QContentTagPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Content tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("literary", "biology", "archaic", "archival").forEach { QContentTag(it) }
            }
        }
    }
}
