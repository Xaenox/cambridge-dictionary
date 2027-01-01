package catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.height
import dev.xaenox.uilib.components.QScaffold
import dev.xaenox.uilib.components.QButtonSize
import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QAudioVariant
import dev.xaenox.uilib.components.QBottomSheet
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QCefrBadge
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QContentTag
import dev.xaenox.uilib.components.QDivider
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogComponentsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s6)) {
        Section("CEFR badge")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { QCefrBadge(it) }
        }
        Section("POS & content tags")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
            QPosTag("adjective"); QPosTag("noun"); QPosTag("verb")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
            QContentTag("literary"); QContentTag("biology"); QContentTag("archaic")
        }
        Section("Chips")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            QChip("transient", onClick = {}, selected = true)
            QChip("fleeting", onClick = {})
            QChip("momentary", onClick = {})
            QChip("disabled", onClick = {}, enabled = false)
        }
        Section("Button")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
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
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
            QButton(onClick = {}, variant = QButtonVariant.Danger) {
                Text("Delete", style = Quire.typography.label)
            }
        }
        Section("Large buttons")
        QButton(onClick = {}, size = QButtonSize.Large, modifier = Modifier.fillMaxWidth()) {
            Text("Continue with Google", style = Quire.typography.label)
        }
        QButton(onClick = {}, loading = true, size = QButtonSize.Large, modifier = Modifier.fillMaxWidth()) {
            Text("Continue with Google", style = Quire.typography.label)
        }
        Section("Scaffold")
        QScaffold(modifier = Modifier.fillMaxWidth().height(Quire.dimensions.feedbackFieldHeight)) { padding ->
            Text("A screen built with Quire", modifier = Modifier.padding(padding).padding(Quire.spacing.s4), style = Quire.typography.body)
        }
        Section("Audio button")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
            QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
            QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
            QAudioButton(playing = false, onClick = {})
            QAudioButton(playing = false, onClick = {}, enabled = false)
        }
        Section("Search field")
        var q1 by rememberSaveable { mutableStateOf("") }
        var q2 by rememberSaveable { mutableStateOf("ephemeral") }
        QSearchField(q1, { q1 = it }, placeholder = "Find a word")
        QSearchField(q2, { q2 = it }, placeholder = "Find a word", onClear = { q2 = "" })
        QSearchField("", {}, placeholder = "Search disabled", enabled = false)
        Section("Word card")
        Column {
            QWordCard("ephemeral", pos = "adj.", cefr = "C1",
                gloss = "Lasting for a very short time; transitory.", onClick = {})
            QDivider()
            QWordCard("transient", pos = "adj.", cefr = "B2",
                gloss = "Lasting only for a short time; impermanent.", onClick = {})
            QDivider()
            QWordCard("evanescent", pos = "adj.", cefr = "C2",
                gloss = "Soon passing out of sight, memory, or existence.", onClick = {})
        }
        Section("Bottom sheet")
        var sheetVisible by rememberSaveable { mutableStateOf(false) }
        QButton(onClick = { sheetVisible = true }) {
            Text("Show bottom sheet", style = Quire.typography.label)
        }
        if (sheetVisible) {
            QBottomSheet(onDismissRequest = { sheetVisible = false }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Quire.spacing.s6),
                    verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3),
                ) {
                    Text(
                        "QBottomSheet",
                        style = Quire.typography.titleM,
                        color = Quire.colors.ink,
                    )
                    Text(
                        "A calm surface for a focused task.",
                        style = Quire.typography.body,
                        color = Quire.colors.inkSecondary,
                    )
                    QButton(onClick = { sheetVisible = false }, variant = QButtonVariant.Primary) {
                        Text("Close", style = Quire.typography.label)
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(text: String) {
    Text(
        text = text.uppercase(),
        style = Quire.typography.caps,
        color = Quire.colors.accent,
    )
}
