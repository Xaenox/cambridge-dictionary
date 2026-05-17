package dev.xaenox.uilib.previews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.xaenox.uilib.components.QSense
import dev.xaenox.uilib.components.QSenseAccordion
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QSenseAccordionPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Senses") {
            var openSense by remember { mutableStateOf<Int?>(0) }
            val senses = listOf(
                QSense(
                    "adj.",
                    "literary",
                    "transitory, fleeting",
                    "Lasting for a very short time; transitory, fleeting.",
                    listOf(
                        "The beauty of cherry blossoms is ephemeral.",
                        "Fame in the internet age is often ephemeral.",
                    ),
                ),
                QSense(
                    "adj.",
                    "biology",
                    "plant with short life cycle",
                    "Of a plant: completing its life-cycle in a few weeks.",
                    listOf("Desert ephemerals complete their life cycle in six weeks."),
                ),
                QSense(
                    "n.",
                    "archival",
                    "of printed matter",
                    "Printed material not intended to be preserved.",
                    listOf("The museum collects ephemera."),
                ),
            )
            QSenseAccordion(
                senses = senses,
                openIndex = openSense,
                onToggle = { i -> openSense = if (openSense == i) null else i },
            )
        }
    }
}

@Preview
@Composable
internal fun QSenseAccordionPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Senses") {
            var openSense by remember { mutableStateOf<Int?>(0) }
            val senses = listOf(
                QSense(
                    "adj.",
                    "literary",
                    "transitory, fleeting",
                    "Lasting for a very short time; transitory, fleeting.",
                    listOf(
                        "The beauty of cherry blossoms is ephemeral.",
                        "Fame in the internet age is often ephemeral.",
                    ),
                ),
                QSense(
                    "adj.",
                    "biology",
                    "plant with short life cycle",
                    "Of a plant: completing its life-cycle in a few weeks.",
                    listOf("Desert ephemerals complete their life cycle in six weeks."),
                ),
                QSense(
                    "n.",
                    "archival",
                    "of printed matter",
                    "Printed material not intended to be preserved.",
                    listOf("The museum collects ephemera."),
                ),
            )
            QSenseAccordion(
                senses = senses,
                openIndex = openSense,
                onToggle = { i -> openSense = if (openSense == i) null else i },
            )
        }
    }
}
