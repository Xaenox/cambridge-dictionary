package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QPosTagPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Parts of speech") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("adjective", "noun", "verb", "adverb").forEach { QPosTag(it) }
            }
        }
    }
}

@Preview
@Composable
internal fun QPosTagPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Parts of speech") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("adjective", "noun", "verb", "adverb").forEach { QPosTag(it) }
            }
        }
    }
}
