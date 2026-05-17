package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogFoundationsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s7)) {
        // Colors
        QSectionDivider("Palette anatomy")
        ColorSwatchGrid()

        // Typography
        QSectionDivider("Typography")
        TypeSpecimens()

        // Spacing
        QSectionDivider("Spacing scale")
        SpacingScale()

        // Radii
        QSectionDivider("Radii")
        RadiiPreview()
    }
}

@Composable
private fun ColorSwatchGrid() {
    val c = Quire.colors
    val swatches = listOf(
        "bg" to c.bg,
        "ruleSoft" to c.ruleSoft,
        "rule" to c.rule,
        "edge" to c.edge,
        "inkMuted" to c.inkMuted,
        "inkSecondary" to c.inkSecondary,
        "ink" to c.ink,
        "accentMuted" to c.accentMuted,
        "accent" to c.accent,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        swatches.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                row.forEach { (name, color) ->
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f)
                                .clip(Quire.shapes.sm)
                                .background(color)
                                .border(0.5.dp, Quire.colors.edge, Quire.shapes.sm),
                        )
                        Text(
                            "--q-${name.replace(Regex("[A-Z]")) { "-${it.value.lowercase()}" }}",
                            color = Quire.colors.ink,
                            style = Quire.typography.mono.copy(fontSize = 11.sp),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                // Pad row to 3 columns
                repeat(3 - row.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TypeSpecimens() {
    val t = Quire.typography
    val rows = listOf<Pair<String, androidx.compose.ui.text.TextStyle>>(
        "display" to t.display,
        "headword" to t.headword,
        "titleL" to t.titleL,
        "titleM" to t.titleM,
        "titleS" to t.titleS,
        "bodyL" to t.bodyL,
        "body" to t.body,
        "bodyItalic" to t.bodyItalic,
        "label" to t.label,
        "caps" to t.caps,
        "mono" to t.mono,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
        rows.forEach { (name, style) ->
            Column {
                Text(
                    name,
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 10.5.sp),
                )
                Text(
                    text = "Lasting but a day",
                    color = Quire.colors.ink,
                    style = style,
                )
            }
        }
    }
}

@Composable
private fun SpacingScale() {
    val s = Quire.spacing
    val rows = listOf(
        "s0" to s.s0, "s1" to s.s1, "s2" to s.s2, "s3" to s.s3, "s4" to s.s4,
        "s5" to s.s5, "s6" to s.s6, "s7" to s.s7, "s8" to s.s8, "s9" to s.s9,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
        rows.forEach { (name, dp) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    color = Quire.colors.ink,
                    style = Quire.typography.mono.copy(fontSize = 12.sp),
                    modifier = Modifier.width(40.dp),
                )
                Text(
                    "${dp.value.toInt()}dp",
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 12.sp),
                    modifier = Modifier.width(60.dp),
                )
                Box(
                    modifier = Modifier
                        .width(dp)
                        .height(14.dp)
                        .background(Quire.colors.accent, Quire.shapes.xs),
                )
            }
        }
    }
}

@Composable
private fun RadiiPreview() {
    val pairs: List<Pair<String, Dp>> = listOf(
        "xs" to 4.dp, "sm" to 6.dp, "md" to 10.dp, "lg" to 14.dp, "pill" to 999.dp,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        pairs.forEach { (name, _) ->
            val shape = when (name) {
                "xs" -> Quire.shapes.xs
                "sm" -> Quire.shapes.sm
                "md" -> Quire.shapes.md
                "lg" -> Quire.shapes.lg
                else -> Quire.shapes.pill
            }
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(shape)
                        .background(Quire.colors.accent),
                )
                Text(
                    name,
                    color = Quire.colors.ink,
                    style = Quire.typography.mono.copy(fontSize = 11.sp),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}
