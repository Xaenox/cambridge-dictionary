package dev.xaenox.uilib.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QCefrBadge(level: String, modifier: Modifier = Modifier) {
    Text(
        text = level,
        color = Quire.colors.accent,
        style = Quire.typography.caps.copy(
            fontSize = 11.sp,
            letterSpacing = (1.5 / 11).em,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .border(0.5.dp, Quire.colors.edge, RoundedCornerShape(3.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
