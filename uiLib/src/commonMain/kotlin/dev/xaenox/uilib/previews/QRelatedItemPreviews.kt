package dev.xaenox.uilib.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QRelatedItem
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
internal fun QRelatedItemPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Related words") {
            val related = listOf("transient", "fleeting", "evanescent", "ethereal")
            Column {
                related.forEachIndexed { idx, w ->
                    if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                    QRelatedItem(word = w, pos = "adj.", onClick = {})
                }
            }
        }
    }
}

@Preview
@Composable
internal fun QRelatedItemPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Related words") {
            val related = listOf("transient", "fleeting", "evanescent", "ethereal")
            Column {
                related.forEachIndexed { idx, w ->
                    if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                    QRelatedItem(word = w, pos = "adj.", onClick = {})
                }
            }
        }
    }
}
