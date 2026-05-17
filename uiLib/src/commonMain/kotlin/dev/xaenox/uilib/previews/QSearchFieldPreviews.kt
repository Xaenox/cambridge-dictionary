package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QSearchFieldPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QSearchField("", onValueChange = {}, placeholder = "Find a word")
                QSearchField("ephemeral", onValueChange = {}, placeholder = "Find a word", onClear = {})
                QSearchField("", onValueChange = {}, placeholder = "Search disabled", enabled = false)
            }
        }
    }
}

@Preview
@Composable
internal fun QSearchFieldPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QSearchField("", onValueChange = {}, placeholder = "Find a word")
                QSearchField("ephemeral", onValueChange = {}, placeholder = "Find a word", onClear = {})
                QSearchField("", onValueChange = {}, placeholder = "Search disabled", enabled = false)
            }
        }
    }
}
