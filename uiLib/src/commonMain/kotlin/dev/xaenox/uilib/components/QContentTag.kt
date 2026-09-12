package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.qEntrance
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun QContentTag(
    text: String,
    modifier: Modifier = Modifier,
    animateEntrance: Boolean = false,
) {
    Text(
        text = text,
        modifier = modifier.qEntrance(animateEntrance),
        color = Quire.colors.accent,
        style = Quire.typography.caps.copy(
            fontSize = 10.5f.sp,
            letterSpacing = (1.4 / 10.5).em,
        ),
    )
}

@Preview
@Composable
internal fun QContentTagPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Content tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("literary", "biology", "archaic", "archival").forEach { QContentTag(it) }
            }
        }
    }
}

@Preview
@Composable
internal fun QContentTagPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Content tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("literary", "biology", "archaic", "archival").forEach { QContentTag(it) }
            }
        }
    }
}
