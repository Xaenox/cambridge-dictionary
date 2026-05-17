package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QChipPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {})
                QChip("transient", onClick = {}, selected = true)
                QChip("transient", onClick = {}, enabled = false)
            }
        }
        PreviewSection("Group") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("momentary", onClick = {})
                QChip("passing", onClick = {})
                QChip("evanescent", onClick = {})
            }
        }
    }
}

@Preview
@Composable
internal fun QChipPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("States") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {})
                QChip("transient", onClick = {}, selected = true)
                QChip("transient", onClick = {}, enabled = false)
            }
        }
        PreviewSection("Group") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QChip("transient", onClick = {}, selected = true)
                QChip("fleeting", onClick = {})
                QChip("momentary", onClick = {})
                QChip("passing", onClick = {})
                QChip("evanescent", onClick = {})
            }
        }
    }
}
