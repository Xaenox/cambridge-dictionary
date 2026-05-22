package dev.xaenox.uilib.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import cambridge_dictionary.uilib.generated.resources.Res
import cambridge_dictionary.uilib.generated.resources.fraunces_italic_var
import cambridge_dictionary.uilib.generated.resources.fraunces_var
import cambridge_dictionary.uilib.generated.resources.inter_var
import cambridge_dictionary.uilib.generated.resources.jetbrains_mono_var
import org.jetbrains.compose.resources.Font

/**
 * Variation settings tuned for each Quire variable font. We include every
 * axis the file actually exposes so the OS / Skia text path doesn't fall
 * back to weird defaults (e.g. Optical Size collapsed to 9pt at headword
 * scale, or italic axis untriggered).
 */
private fun frauncesVariation(weight: FontWeight, opticalSizeSp: Float): FontVariation.Settings =
    FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("opsz", opticalSizeSp),
        FontVariation.Setting("SOFT", 50f),  // mid value, default look
        FontVariation.Setting("WONK", 0f),   // off — no quirky alternates
    )

private fun interVariation(weight: FontWeight, opticalSizeSp: Float): FontVariation.Settings =
    FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("opsz", opticalSizeSp),
    )

private fun monoVariation(weight: FontWeight): FontVariation.Settings =
    FontVariation.Settings(FontVariation.weight(weight.weight))

@Composable
fun rememberQuireFonts(): QuireFonts {
    val serif = FontFamily(
        Font(Res.font.fraunces_var, weight = FontWeight.Normal,   variationSettings = frauncesVariation(FontWeight.Normal,   14f)),
        Font(Res.font.fraunces_var, weight = FontWeight.Medium,   variationSettings = frauncesVariation(FontWeight.Medium,   16f)),
        Font(Res.font.fraunces_var, weight = FontWeight.SemiBold, variationSettings = frauncesVariation(FontWeight.SemiBold, 32f)),
        Font(Res.font.fraunces_var, weight = FontWeight.Bold,     variationSettings = frauncesVariation(FontWeight.Bold,     40f)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Normal,   style = FontStyle.Italic, variationSettings = frauncesVariation(FontWeight.Normal,   14f)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Medium,   style = FontStyle.Italic, variationSettings = frauncesVariation(FontWeight.Medium,   16f)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.SemiBold, style = FontStyle.Italic, variationSettings = frauncesVariation(FontWeight.SemiBold, 24f)),
    )
    val sans = FontFamily(
        Font(Res.font.inter_var, weight = FontWeight.Normal,   variationSettings = interVariation(FontWeight.Normal,   14f)),
        Font(Res.font.inter_var, weight = FontWeight.Medium,   variationSettings = interVariation(FontWeight.Medium,   14f)),
        Font(Res.font.inter_var, weight = FontWeight.SemiBold, variationSettings = interVariation(FontWeight.SemiBold, 18f)),
        Font(Res.font.inter_var, weight = FontWeight.Bold,     variationSettings = interVariation(FontWeight.Bold,     24f)),
    )
    val mono = FontFamily(
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Normal, variationSettings = monoVariation(FontWeight.Normal)),
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Medium, variationSettings = monoVariation(FontWeight.Medium)),
    )
    return remember { QuireFonts(serif, sans, mono) }
}

@Immutable
data class QuireFonts(
    val serif: FontFamily,
    val sans: FontFamily,
    val mono: FontFamily,
)