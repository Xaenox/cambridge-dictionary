package dev.xaenox.uilib.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.foundation.QFlatIndication
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

data class QSense(
    val pos: String,
    val tag: String? = null,
    val short: String,
    val full: String,
    val examples: List<String> = emptyList(),
)

@Composable
fun QSenseAccordion(
    senses: List<QSense>,
    openIndex: Int?,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().animateContentSize()) {
        senses.forEachIndexed { index, sense ->
            if (index > 0) {
                HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.ruleSoft)
            }
            QSenseRow(
                number = index + 1,
                sense = sense,
                open = openIndex == index,
                onClick = { onToggle(index) },
            )
        }
    }
}

@Composable
private fun QSenseRow(number: Int, sense: QSense, open: Boolean, onClick: () -> Unit) {
    val c = Quire.colors
    val hoverColor = Quire.colors.ruleSoft
    val pressedColor = Quire.colors.rule
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = QFlatIndication(hoverColor = hoverColor, pressedColor = pressedColor),
                onClick = onClick,
            )
            .padding(vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Numeral circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (open) c.accent else Color.Transparent)
                    .border(0.5.dp, if (open) c.accent else c.rule, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    color = if (open) c.bg else c.inkSecondary,
                    style = Quire.typography.titleS.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = sense.pos,
                        color = c.inkSecondary,
                        style = Quire.typography.bodyItalic.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 18.75.sp, // 12.5 × 1.5
                        ),
                    )
                    if (sense.tag != null) QContentTag(sense.tag)
                }
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    if (open) {
                        Text(
                            text = sense.full,
                            color = c.ink,
                            style = Quire.typography.bodyL.copy(fontSize = 16.sp),
                        )
                    } else {
                        Text(
                            text = sense.short,
                            color = c.inkSecondary,
                            style = Quire.typography.bodyL.copy(
                                fontSize = 14.5.sp,
                                fontStyle = FontStyle.Italic,
                            ),
                        )
                    }
                }
            }
            Icon(
                imageVector = IconArrowRight,
                contentDescription = null,
                tint = c.inkMuted,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(if (open) 90f else 0f),
            )
        }
        if (open) {
            Column(modifier = Modifier.padding(start = 40.dp, top = 8.dp)) {
                sense.examples.forEach { ex ->
                    Row(modifier = Modifier.padding(top = 7.dp)) {
                        Text(
                            text = "— ",
                            color = c.accentMuted,
                            style = Quire.typography.bodyItalic.copy(fontSize = 14.5.sp),
                        )
                        Text(
                            text = ex,
                            color = c.inkSecondary,
                            style = Quire.typography.bodyItalic.copy(fontSize = 14.5.sp),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
internal fun QSenseAccordionPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Senses") {
            var openSense by remember { mutableStateOf<Int?>(0) }
            val senses = listOf(
                QSense(
                    "adj.",
                    "literary",
                    "transitory, fleeting",
                    "Lasting for a very short time; transitory, fleeting.",
                    listOf(
                        "The beauty of cherry blossoms is ephemeral.",
                        "Fame in the internet age is often ephemeral.",
                    ),
                ),
                QSense(
                    "adj.",
                    "biology",
                    "plant with short life cycle",
                    "Of a plant: completing its life-cycle in a few weeks.",
                    listOf("Desert ephemerals complete their life cycle in six weeks."),
                ),
                QSense(
                    "n.",
                    "archival",
                    "of printed matter",
                    "Printed material not intended to be preserved.",
                    listOf("The museum collects ephemera."),
                ),
            )
            QSenseAccordion(
                senses = senses,
                openIndex = openSense,
                onToggle = { i -> openSense = if (openSense == i) null else i },
            )
        }
    }
}

@Preview
@Composable
internal fun QSenseAccordionPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Senses") {
            var openSense by remember { mutableStateOf<Int?>(0) }
            val senses = listOf(
                QSense(
                    "adj.",
                    "literary",
                    "transitory, fleeting",
                    "Lasting for a very short time; transitory, fleeting.",
                    listOf(
                        "The beauty of cherry blossoms is ephemeral.",
                        "Fame in the internet age is often ephemeral.",
                    ),
                ),
                QSense(
                    "adj.",
                    "biology",
                    "plant with short life cycle",
                    "Of a plant: completing its life-cycle in a few weeks.",
                    listOf("Desert ephemerals complete their life cycle in six weeks."),
                ),
                QSense(
                    "n.",
                    "archival",
                    "of printed matter",
                    "Printed material not intended to be preserved.",
                    listOf("The museum collects ephemera."),
                ),
            )
            QSenseAccordion(
                senses = senses,
                openIndex = openSense,
                onToggle = { i -> openSense = if (openSense == i) null else i },
            )
        }
    }
}
