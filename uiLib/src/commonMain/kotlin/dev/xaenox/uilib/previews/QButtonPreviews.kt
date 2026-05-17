package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QButtonPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Variants") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QButton(onClick = {}, variant = QButtonVariant.Primary) {
                    Text("Save", style = Quire.typography.label)
                }
                QButton(onClick = {}) {
                    Text("Collection", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Ghost) {
                    Text("Share", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
            }
        }
        PreviewSection("Disabled") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
        }
        PreviewSection("With leading icon") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, leadingIcon = QIcons.Star) {
                Text("Saved", style = Quire.typography.label)
            }
        }
    }
}

@Preview
@Composable
internal fun QButtonPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Variants") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QButton(onClick = {}, variant = QButtonVariant.Primary) {
                    Text("Save", style = Quire.typography.label)
                }
                QButton(onClick = {}) {
                    Text("Collection", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Ghost) {
                    Text("Share", style = Quire.typography.label)
                }
                QButton(onClick = {}, variant = QButtonVariant.Icon, leadingIcon = QIcons.More) {}
            }
        }
        PreviewSection("Disabled") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
        }
        PreviewSection("With leading icon") {
            QButton(onClick = {}, variant = QButtonVariant.Primary, leadingIcon = QIcons.Star) {
                Text("Saved", style = Quire.typography.label)
            }
        }
    }
}
