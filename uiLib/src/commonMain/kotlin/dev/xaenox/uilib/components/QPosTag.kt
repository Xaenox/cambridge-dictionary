package dev.xaenox.uilib.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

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
