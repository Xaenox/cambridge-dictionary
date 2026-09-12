package catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QFormsList
import dev.xaenox.uilib.components.QRelatedItem
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.components.QSense
import dev.xaenox.uilib.components.QSenseAccordion
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogPatternsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s6)) {
        Section("Section divider")
        QSectionDivider("Senses")
        QSectionDivider("Senses", count = 4)
        QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
        Section("Word forms")
        QFormsList(
            items = listOf(
                "comparative" to "more ephemeral",
                "superlative" to "most ephemeral",
                "noun" to "ephemerality",
                "adverb" to "ephemerally",
            ),
        )
        Section("Related words")
        QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
        val related = listOf("transient", "fleeting", "evanescent", "ethereal")
        related.forEachIndexed { idx, w ->
            if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            QRelatedItem(word = w, pos = "adj.", onClick = {})
        }
        Section("Sense accordion")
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

@Composable
private fun Section(text: String) {
    Text(
        text = text.uppercase(),
        style = Quire.typography.caps,
        color = Quire.colors.accent,
    )
}
