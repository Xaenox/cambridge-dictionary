package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QSectionDividerPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Variants") {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                QSectionDivider("Senses")
                QSectionDivider("Senses", count = 4)
                QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            }
        }
    }
}

@Preview
@Composable
internal fun QSectionDividerPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Variants") {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                QSectionDivider("Senses")
                QSectionDivider("Senses", count = 4)
                QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            }
        }
    }
}
