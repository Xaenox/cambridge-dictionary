package dev.xaenox.uilib.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QContentTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Quire.colors.accent,
        style = Quire.typography.caps.copy(
            fontSize = 10.5f.sp,
            letterSpacing = (1.4 / 10.5).em,
        ),
    )
}
