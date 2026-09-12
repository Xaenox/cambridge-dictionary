package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette

@Composable
fun CatalogPaletteSwitch(
    selected: QuirePalette,
    onSelect: (QuirePalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(Quire.colors.bg)
            .padding(horizontal = Quire.spacing.s5, vertical = Quire.spacing.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "PALETTE",
            style = Quire.typography.caps,
            color = Quire.colors.inkMuted,
        )
        Row(modifier = Modifier.padding(start = Quire.spacing.s3)) {
            QuirePalette.entries.forEach { p ->
                val isOn = p == selected
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(p.colors.bg)
                        .border(
                            width = if (isOn) 1.dp else 0.dp,
                            color = if (isOn) Quire.colors.ink else Color.Transparent,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(p) },
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(p.colors.accent)
                            .border(1.2.dp, p.colors.bg, CircleShape),
                    )
                }
            }
        }
    }
}
