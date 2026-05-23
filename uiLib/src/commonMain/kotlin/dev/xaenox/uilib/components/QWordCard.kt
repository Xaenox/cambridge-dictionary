package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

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
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = Quire.motion
    val nudge by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = motion.emphasisSpec,
        label = "qWordCardNudge",
    )
    val chevronTint by animateColorAsState(
        targetValue = if (pressed) Quire.colors.inkSecondary else Quire.colors.inkMuted,
        animationSpec = motion.stateColorSpec,
        label = "qWordCardChevron",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .qClickable(
                onClick = onClick,
                haptic = QHapticType.Tap,
                interactionSource = interactionSource,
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
                tint = chevronTint,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer { translationX = nudge * 3.dp.toPx() },
            )
        }
    }
}

@Preview
@Composable
internal fun QWordCardPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Word cards") {
            Column {
                QWordCard(
                    "ephemeral",
                    pos = "adj.",
                    cefr = "C1",
                    gloss = "Lasting for a very short time; transitory.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "transient",
                    pos = "adj.",
                    cefr = "B2",
                    gloss = "Lasting only for a short time; impermanent.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "evanescent",
                    pos = "adj.",
                    cefr = "C2",
                    gloss = "Soon passing out of sight, memory, or existence.",
                    onClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
internal fun QWordCardPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Word cards") {
            Column {
                QWordCard(
                    "ephemeral",
                    pos = "adj.",
                    cefr = "C1",
                    gloss = "Lasting for a very short time; transitory.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "transient",
                    pos = "adj.",
                    cefr = "B2",
                    gloss = "Lasting only for a short time; impermanent.",
                    onClick = {},
                )
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                QWordCard(
                    "evanescent",
                    pos = "adj.",
                    cefr = "C2",
                    gloss = "Soon passing out of sight, memory, or existence.",
                    onClick = {},
                )
            }
        }
    }
}
