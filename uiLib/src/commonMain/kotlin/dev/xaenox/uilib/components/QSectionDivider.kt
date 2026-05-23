package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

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
            val hoverColor = Quire.colors.ruleSoft
            val pressedColor = Quire.colors.rule
            val interactionSource = remember { MutableInteractionSource() }
            Text(
                text = action,
                color = Quire.colors.accent,
                style = Quire.typography.label.copy(fontSize = 12.sp),
                modifier = Modifier
                    .clickable(
                        interactionSource = interactionSource,
                        indication = QFlatIndication(hoverColor = hoverColor, pressedColor = pressedColor),
                        onClick = onActionClick,
                    )
                    .padding(start = 6.dp),
            )
        }
    }
}

@Preview
@Composable
internal fun QSectionDividerPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Variants") {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                QSectionDivider("Senses")
                QSectionDivider("Senses", count = 4)
                QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            }
        }
    }
}

@Preview
@Composable
internal fun QSectionDividerPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Variants") {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                QSectionDivider("Senses")
                QSectionDivider("Senses", count = 4)
                QSectionDivider("Related", count = 12, action = "All 12 →", onActionClick = {})
            }
        }
    }
}
