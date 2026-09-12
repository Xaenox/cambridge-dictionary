package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.qEntrance
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun QFormsList(
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    animateEntrance: Boolean = false,
) {
    val motion = Quire.motion
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, (label, value) ->
            // Each row (with its leading divider) rises + fades in, staggered. Opt-in so
            // static tables and re-entry in scrolling contexts stay unaffected.
            Column(
                modifier = Modifier.qEntrance(
                    enabled = animateEntrance,
                    delayMillis = index * motion.staggerMillis,
                    rise = 4.dp,
                ),
            ) {
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = Quire.colors.ruleSoft,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = label,
                        color = Quire.colors.inkSecondary,
                        style = Quire.typography.bodyItalic.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.5.sp, // 13 × 1.5
                        ),
                        modifier = Modifier.width(110.dp),
                    )
                    Text(
                        text = value,
                        color = Quire.colors.ink,
                        style = Quire.typography.bodyL.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}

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
