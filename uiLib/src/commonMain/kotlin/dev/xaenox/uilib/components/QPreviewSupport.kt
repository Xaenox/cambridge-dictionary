package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme

@Composable
internal fun PreviewScaffold(
    palette: QuirePalette,
    content: @Composable () -> Unit,
) {
    QuireTheme(palette) {
        Surface(color = Quire.colors.bg) {
            Column(
                modifier = Modifier
                    .background(Quire.colors.bg)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
internal fun PreviewSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = Quire.typography.caps,
            color = Quire.colors.inkMuted,
        )
        content()
    }
}
