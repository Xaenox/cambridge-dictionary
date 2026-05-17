package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QWordCardPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Word cards") {
            Column {
                QWordCard(
                    "ephemeral",
                    pos = "adj.",
                    cefr = "C1",
                    gloss = "Lasting for a very short time; transitory.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "transient",
                    pos = "adj.",
                    cefr = "B2",
                    gloss = "Lasting only for a short time; impermanent.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "evanescent",
                    pos = "adj.",
                    cefr = "C2",
                    gloss = "Soon passing out of sight, memory, or existence.",
                    onClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
internal fun QWordCardPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Word cards") {
            Column {
                QWordCard(
                    "ephemeral",
                    pos = "adj.",
                    cefr = "C1",
                    gloss = "Lasting for a very short time; transitory.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "transient",
                    pos = "adj.",
                    cefr = "B2",
                    gloss = "Lasting only for a short time; impermanent.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "evanescent",
                    pos = "adj.",
                    cefr = "C2",
                    gloss = "Soon passing out of sight, memory, or existence.",
                    onClick = {},
                )
            }
        }
    }
}
