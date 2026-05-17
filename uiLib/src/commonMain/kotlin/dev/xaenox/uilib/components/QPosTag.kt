package dev.xaenox.uilib.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QPosTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Quire.colors.inkSecondary,
        style = Quire.typography.bodyL.copy(
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic,
        ),
    )
}
