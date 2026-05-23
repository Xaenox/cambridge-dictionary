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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
fun QRelatedItem(
    word: String,
    pos: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = Quire.motion
    // Chevron leans toward its destination and brightens while pressed.
    val nudge by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = motion.emphasisSpec,
        label = "qRelatedNudge",
    )
    val chevronTint by animateColorAsState(
        targetValue = if (pressed) Quire.colors.inkSecondary else Quire.colors.inkMuted,
        animationSpec = motion.stateColorSpec,
        label = "qRelatedChevron",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .qClickable(
                onClick = onClick,
                haptic = QHapticType.Tap,
                interactionSource = interactionSource,
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = word,
            color = Quire.colors.ink,
            style = Quire.typography.titleS.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2 / 18).em,
            ),
        )
        Text(
            text = pos,
            color = Quire.colors.inkSecondary,
            style = Quire.typography.bodyL.copy(
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
            ),
            modifier = Modifier.weight(1f),
        )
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

@Preview
@Composable
internal fun QRelatedItemPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Related words") {
            val related = listOf("transient", "fleeting", "evanescent", "ethereal")
            Column {
                related.forEachIndexed { idx, w ->
                    if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                    QRelatedItem(word = w, pos = "adj.", onClick = {})
                }
            }
        }
    }
}

@Preview
@Composable
internal fun QRelatedItemPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Related words") {
            val related = listOf("transient", "fleeting", "evanescent", "ethereal")
            Column {
                related.forEachIndexed { idx, w ->
                    if (idx > 0) HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
                    QRelatedItem(word = w, pos = "adj.", onClick = {})
                }
            }
        }
    }
}
