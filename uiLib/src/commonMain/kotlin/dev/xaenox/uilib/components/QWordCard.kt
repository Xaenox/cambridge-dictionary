package dev.xaenox.uilib.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire

@Composable
fun QWordCard(
    word: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pos: String? = null,
    cefr: String? = null,
    gloss: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    showChevron: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = QFlatIndication(
                    hoverColor = Quire.colors.ruleSoft,
                    pressedColor = Quire.colors.rule,
                ),
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = word,
                    color = Quire.colors.ink,
                    style = Quire.typography.titleS.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3 / 19).em,
                    ),
                )
                if (pos != null) {
                    Text(
                        text = pos,
                        color = Quire.colors.inkSecondary,
                        style = Quire.typography.bodyItalic.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.5.sp, // 13 × 1.5
                        ),
                    )
                }
                if (cefr != null) {
                    QCefrBadge(level = cefr)
                }
            }
            if (gloss != null) {
                Text(
                    text = gloss,
                    color = Quire.colors.inkSecondary,
                    style = Quire.typography.bodyL.copy(
                        fontSize = 14.sp,
                        lineHeight = 19.6.sp, // 14 × 1.4
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (trailing != null) trailing()
        if (showChevron) {
            Icon(
                imageVector = IconArrowRight,
                contentDescription = null,
                tint = Quire.colors.inkMuted,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
