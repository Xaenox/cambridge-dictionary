package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.theme.Quire

@Composable
fun QSectionDivider(
    label: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    action: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.uppercase(),
            color = Quire.colors.accent,
            style = Quire.typography.caps.copy(
                fontSize = 11.5f.sp,
                letterSpacing = (2.5 / 11.5).em,
            ),
        )
        if (count != null) {
            Text(
                text = " · $count",
                color = Quire.colors.inkMuted,
                style = Quire.typography.bodyItalic.copy(fontSize = 12.sp),
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        val ruleColor = Quire.colors.rule
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .weight(1f)
                .height(1.dp)
                .drawBehind {
                    drawLine(
                        color = ruleColor,
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 0.5.dp.toPx(),
                    )
                },
        )
        if (action != null && onActionClick != null) {
            Text(
                text = action,
                color = Quire.colors.accent,
                style = Quire.typography.label.copy(fontSize = 12.sp),
                modifier = Modifier
                    .clickable(onClick = onActionClick)
                    .padding(start = 6.dp),
            )
        }
    }
}
