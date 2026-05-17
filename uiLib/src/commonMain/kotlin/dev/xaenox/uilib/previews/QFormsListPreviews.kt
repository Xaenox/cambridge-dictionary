package dev.xaenox.uilib.previews

import androidx.compose.runtime.Composable
import dev.xaenox.uilib.components.QFormsList
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QFormsListPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Inflected forms") {
            QFormsList(
                items = listOf(
                    "comparative" to "more ephemeral",
                    "superlative" to "most ephemeral",
                    "noun" to "ephemerality",
                    "adverb" to "ephemerally",
                ),
            )
        }
    }
}

@Preview
@Composable
internal fun QFormsListPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Inflected forms") {
            QFormsList(
                items = listOf(
                    "comparative" to "more ephemeral",
                    "superlative" to "most ephemeral",
                    "noun" to "ephemerality",
                    "adverb" to "ephemerally",
                ),
            )
        }
    }
}
