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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire

@Composable
fun CatalogFoundationsTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s7)) {
        // Colors
        QSectionDivider("Palette anatomy")
        ColorSwatchGrid()

        // Type families (Fraunces / Inter / JetBrains Mono cards)
        QSectionDivider("Type families")
        TypeFamilies()

        // Typography (11 type roles with role-specific sample text)
        QSectionDivider("Type scale")
        TypeSpecimens()

        // Spacing
        QSectionDivider("Spacing scale")
        SpacingScale()

        // Radii
        QSectionDivider("Radii")
        RadiiPreview()

        // Iconography
        QSectionDivider("Iconography")
        IconographyPreview()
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
        "danger" to c.danger,
        "onDanger" to c.onDanger,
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
    val rows = listOf(
        TypeRow("display", t.display, "ephemeral"),
        TypeRow("headword", t.headword, "ephemeral"),
        TypeRow("titleL", t.titleL, "Lasting but a day"),
        TypeRow("titleM", t.titleM, "Lasting but a day"),
        TypeRow("titleS", t.titleS, "Lasting but a day"),
        TypeRow("bodyL", t.bodyL, "Lasting for a very short time; transitory, fleeting; of short duration in feeling, fame, or fashion."),
        TypeRow("body", t.body, "Save this word to your collection. The card will appear in History under today's entries."),
        TypeRow("bodyItalic", t.bodyItalic, "— The beauty of cherry blossoms is ephemeral."),
        TypeRow("label", t.label, "Save · Collection · Share"),
        TypeRow("caps", t.caps, "Synonyms · Antonyms · Word forms"),
        TypeRow("mono", t.mono, "/ɪˈfem.ər.əl/ · #0F2547 · --q-accent"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
        rows.forEach { row ->
            Column {
                Text(
                    row.name,
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 10.5.sp),
                )
                Text(
                    text = row.sample,
                    color = Quire.colors.ink,
                    style = row.style,
                )
            }
        }
    }
}

private data class TypeRow(val name: String, val style: TextStyle, val sample: String)

@Composable
private fun TypeFamilies() {
    val t = Quire.typography
    val families = listOf(
        TypeFamilyCard(
            capsLabel = "Serif · content",
            sample = "Fraunces",
            sampleStyle = t.headword.copy(
                fontSize = 44.sp,
                lineHeight = 44.sp,
                letterSpacing = (-1.0 / 44).em,
            ),
            description = "Variable optical-size serif. Used for headwords, definitions, synonyms (italic), section labels (small-caps), and POS abbreviations (italic).",
            meta = "weights 400, 500, 600, 700  ·  italic 400, 500  ·  features: smcp",
        ),
        TypeFamilyCard(
            capsLabel = "Sans · chrome",
            sample = "Inter",
            sampleStyle = t.body.copy(
                fontSize = 44.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 44.sp,
                letterSpacing = (-1.4 / 44).em,
            ),
            description = "Neutral grotesque. Used for navigation, buttons, status, captions, and any UI text that should stay anonymous to let the content breathe.",
            meta = "weights 400, 500, 600, 700",
        ),
        TypeFamilyCard(
            capsLabel = "Mono · phonetic",
            sample = "JetBrains",
            sampleStyle = t.mono.copy(
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 30.sp,
                letterSpacing = (-0.6 / 30).em,
            ),
            description = "Monospace for IPA pronunciation, key/value displays, and tokens in this documentation.",
            meta = "weights 400, 500  ·  IPA-safe glyph set",
        ),
    )

    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        families.forEach { fam ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(Quire.shapes.md)
                    .border(0.5.dp, Quire.colors.edge, Quire.shapes.md)
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
                    Text(
                        fam.capsLabel.uppercase(),
                        color = Quire.colors.inkMuted,
                        style = t.caps,
                    )
                    Text(
                        fam.sample,
                        color = Quire.colors.ink,
                        style = fam.sampleStyle,
                    )
                    Text(
                        fam.description,
                        color = Quire.colors.inkSecondary,
                        style = t.bodyL.copy(fontSize = 14.sp),
                    )
                    Text(
                        fam.meta,
                        color = Quire.colors.inkMuted,
                        style = t.mono.copy(fontSize = 11.sp),
                    )
                }
            }
        }
    }
}

private data class TypeFamilyCard(
    val capsLabel: String,
    val sample: String,
    val sampleStyle: TextStyle,
    val description: String,
    val meta: String,
)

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
    data class RadiusEntry(val name: String, val sizeLabel: String, val usage: String)
    val entries = listOf(
        RadiusEntry("xs", "4dp", "badges"),
        RadiusEntry("sm", "6dp", "code blocks"),
        RadiusEntry("md", "10dp", "buttons"),
        RadiusEntry("lg", "14dp", "sheets"),
        RadiusEntry("pill", "∞", "chips"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
        entries.forEach { entry ->
            val shape = when (entry.name) {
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
                    entry.name,
                    color = Quire.colors.ink,
                    style = Quire.typography.mono.copy(fontSize = 11.sp),
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    entry.sizeLabel,
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 10.5.sp),
                )
                Text(
                    entry.usage,
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.mono.copy(fontSize = 10.5.sp),
                )
            }
        }
    }
}

@Composable
private fun IconographyPreview() {
    // Stroke specification row
    Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(Quire.shapes.md)
                .border(0.5.dp, Quire.colors.edge, Quire.shapes.md)
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)) {
                Text(
                    "STROKE SPECIFICATION",
                    color = Quire.colors.inkMuted,
                    style = Quire.typography.caps,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s6),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = QIcons.Search,
                        contentDescription = null,
                        tint = Quire.colors.ink,
                        modifier = Modifier.size(32.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        StrokeSpecRow("stroke", "1.75")
                        StrokeSpecRow("linecap", "round")
                        StrokeSpecRow("linejoin", "round")
                        StrokeSpecRow("viewBox", "0 0 24 24")
                    }
                }
            }
        }

        // Icon grid — 34 QIcons in chunks of 4 per row
        data class IconEntry(val name: String, val image: ImageVector)
        val icons = listOf(
            IconEntry("search", QIcons.Search),
            IconEntry("x", QIcons.Cross),
            IconEntry("chevL", QIcons.ChevLeft),
            IconEntry("chevR", QIcons.ChevRight),
            IconEntry("chevD", QIcons.ChevDown),
            IconEntry("star", QIcons.Star),
            IconEntry("starF", QIcons.StarFilled),
            IconEntry("speaker", QIcons.Speaker),
            IconEntry("clipboard", QIcons.Clipboard),
            IconEntry("clock", QIcons.Clock),
            IconEntry("book", QIcons.Book),
            IconEntry("user", QIcons.User),
            IconEntry("plus", QIcons.Plus),
            IconEntry("share", QIcons.Share),
            IconEntry("more", QIcons.More),
            IconEntry("bell", QIcons.Bell),
            IconEntry("flame", QIcons.Flame),
            IconEntry("folder", QIcons.Folder),
            IconEntry("filter", QIcons.Filter),
            IconEntry("mic", QIcons.Mic),
            IconEntry("check", QIcons.Check),
            IconEntry("menu", QIcons.Menu),
            IconEntry("home", QIcons.Home),
            IconEntry("sparkles", QIcons.Sparkles),
            IconEntry("mail", QIcons.Mail),
            IconEntry("settings", QIcons.Settings),
            IconEntry("settingsF", QIcons.SettingsSelected),
            IconEntry("back", QIcons.Back),
            IconEntry("arrowR", QIcons.ArrowRight),
            IconEntry("delete", QIcons.Delete),
            IconEntry("xFilled", QIcons.CrossFilled),
            IconEntry("favorites", QIcons.Favorites),
            IconEntry("favoritesF", QIcons.FavoritesSelected),
            IconEntry("homeF", QIcons.HomeSelected),
        )
        Column(verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
            icons.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2)) {
                    row.forEach { entry ->
                        IconCell(name = entry.name, image = entry.image, modifier = Modifier.weight(1f))
                    }
                    repeat(4 - row.size) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StrokeSpecRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            color = Quire.colors.inkMuted,
            style = Quire.typography.mono.copy(fontSize = 11.sp),
            modifier = Modifier.width(72.dp),
        )
        Text(
            value,
            color = Quire.colors.ink,
            style = Quire.typography.mono.copy(fontSize = 11.sp),
        )
    }
}

@Composable
private fun IconCell(name: String, image: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(Quire.shapes.sm)
            .border(0.5.dp, Quire.colors.ruleSoft, Quire.shapes.sm)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = image,
            contentDescription = name,
            tint = Quire.colors.ink,
            modifier = Modifier.size(22.dp),
        )
        Text(
            name,
            color = Quire.colors.inkMuted,
            style = Quire.typography.mono.copy(fontSize = 10.5.sp),
        )
    }
}
