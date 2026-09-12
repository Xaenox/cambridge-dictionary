package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun QPosTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Quire.colors.inkSecondary,
        style = Quire.typography.bodyItalic.copy(
            fontSize = 14.sp,
            lineHeight = 21.sp, // 14 × 1.5
        ),
    )
}

@Preview
@Composable
internal fun QPosTagPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Parts of speech") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("adjective", "noun", "verb", "adverb").forEach { QPosTag(it) }
            }
        }
    }
}

@Preview
@Composable
internal fun QPosTagPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Parts of speech") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("adjective", "noun", "verb", "adverb").forEach { QPosTag(it) }
            }
        }
    }
}
