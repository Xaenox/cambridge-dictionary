package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QCefrBadge
import dev.xaenox.uilib.components.QContentTag
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QAudioVariant
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QChip
import androidx.compose.material3.HorizontalDivider
import dev.xaenox.uilib.components.QFormsList
import dev.xaenox.uilib.components.QRelatedItem
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.components.QSense
import dev.xaenox.uilib.components.QSenseAccordion
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme

@Composable
fun QuireCatalogScreen(modifier: Modifier = Modifier) {
    var palette by rememberSaveable { mutableStateOf(QuirePalette.Navy) }

    QuireTheme(palette) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Quire.colors.bg),
        ) {
            CatalogPaletteSwitch(
                selected = palette,
                onSelect = { palette = it },
            )

            var tab by rememberSaveable { mutableStateOf(0) }
            TabRow(selectedTabIndex = tab) {
                listOf("Foundations", "Components", "Patterns").forEachIndexed { i, label ->
                    Tab(
                        selected = tab == i,
                        onClick = { tab = i },
                        text = { Text(label) },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Quire.spacing.s5),
            ) {
                when (tab) {
                    0 -> CatalogFoundationsTab()
                    1 -> CatalogComponentsTab()
                    2 -> CatalogPatternsTab()
                }
            }
        }
    }
}

// Stubs — filled in by Tasks 21-23.
@Composable internal fun CatalogFoundationsTab() {
    Text("Foundations — pending", style = Quire.typography.body, color = Quire.colors.ink)
}
@Composable internal fun CatalogComponentsTab() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s6)) {
        SectionHeader("CEFR badge")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { QCefrBadge(it) }
        }
        SectionHeader("POS & content tags")
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
            QPosTag("adjective"); QPosTag("noun"); QPosTag("verb")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
            QContentTag("literary"); QContentTag("biology"); QContentTag("archaic")
        }
        SectionHeader("Section divider")
        QSectionDivider("Senses")
        QSectionDivider("Senses", count = 4)
        QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
        SectionHeader("Chips")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QChip("transient", onClick = {}, selected = true)
            QChip("fleeting", onClick = {})
            QChip("momentary", onClick = {})
            QChip("disabled", onClick = {}, enabled = false)
        }
        SectionHeader("Button")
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QButton(onClick = {}, variant = QButtonVariant.Primary, enabled = false) {
                Text("Disabled", style = Quire.typography.label)
            }
        }
        SectionHeader("Audio button")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            QAudioButton(playing = false, onClick = {}, variant = QAudioVariant.Primary)
            QAudioButton(playing = true, onClick = {}, variant = QAudioVariant.Primary)
            QAudioButton(playing = false, onClick = {})
            QAudioButton(playing = false, onClick = {}, enabled = false)
        }
        SectionHeader("Search field")
        var q1 by rememberSaveable { mutableStateOf("") }
        var q2 by rememberSaveable { mutableStateOf("ephemeral") }
        QSearchField(q1, { q1 = it }, placeholder = "Find a word")
        QSearchField(q2, { q2 = it }, placeholder = "Find a word", onClear = { q2 = "" })
        QSearchField("", {}, placeholder = "Search disabled", enabled = false)
        SectionHeader("Word card")
        Column {
            QWordCard("ephemeral", pos = "adj.", cefr = "C1",
                gloss = "Lasting for a very short time; transitory.", onClick = {})
            HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            QWordCard("transient", pos = "adj.", cefr = "B2",
                gloss = "Lasting only for a short time; impermanent.", onClick = {})
            HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            QWordCard("evanescent", pos = "adj.", cefr = "C2",
                gloss = "Soon passing out of sight, memory, or existence.", onClick = {})
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = Quire.typography.caps,
        color = Quire.colors.accent,
    )
}
@Composable internal fun CatalogPatternsTab() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s6)) {
        SectionHeader("Word forms")
        QFormsList(
            items = listOf(
                "comparative" to "more ephemeral",
                "superlative" to "most ephemeral",
                "noun" to "ephemerality",
                "adverb" to "ephemerally",
            ),
        )
        SectionHeader("Related words")
        QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
        val related = listOf("transient", "fleeting", "evanescent", "ethereal")
        related.forEachIndexed { idx, w ->
            if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            QRelatedItem(word = w, pos = "adj.", onClick = {})
        }
        SectionHeader("Sense accordion")
        QSectionDivider("Senses", count = 4)
        var openSense by rememberSaveable { mutableStateOf<Int?>(0) }
        val senses = listOf(
            QSense(
                pos = "adj.",
                tag = "literary",
                short = "transitory, fleeting",
                full = "Lasting for a very short time; transitory, fleeting; of short duration in feeling, fame, or fashion.",
                examples = listOf(
                    "The beauty of cherry blossoms is ephemeral.",
                    "Fame in the internet age is often ephemeral.",
                ),
            ),
            QSense(
                pos = "adj.",
                tag = "biology",
                short = "plant with short life cycle",
                full = "Of a plant: completing its life-cycle in a few weeks.",
                examples = listOf("Desert ephemerals complete their life cycle in six weeks."),
            ),
            QSense(
                pos = "n.",
                tag = "archival",
                short = "of printed matter",
                full = "Printed material not intended to be preserved.",
                examples = listOf("The museum collects ephemera."),
            ),
        )
        QSenseAccordion(
            senses = senses,
            openIndex = openSense,
            onToggle = { i -> openSense = if (openSense == i) null else i },
        )
    }
}
