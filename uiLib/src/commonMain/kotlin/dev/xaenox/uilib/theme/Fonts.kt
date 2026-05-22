package dev.xaenox.uilib.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import cambridge_dictionary.uilib.generated.resources.Res
import cambridge_dictionary.uilib.generated.resources.fraunces_400
import cambridge_dictionary.uilib.generated.resources.fraunces_500
import cambridge_dictionary.uilib.generated.resources.fraunces_600
import cambridge_dictionary.uilib.generated.resources.fraunces_700
import cambridge_dictionary.uilib.generated.resources.fraunces_italic_400
import cambridge_dictionary.uilib.generated.resources.fraunces_italic_500
import cambridge_dictionary.uilib.generated.resources.fraunces_italic_600
import cambridge_dictionary.uilib.generated.resources.inter_var
import cambridge_dictionary.uilib.generated.resources.jetbrains_mono_var
import org.jetbrains.compose.resources.Font

/** Variation settings for the variable fonts (Inter, JetBrains Mono).
 *  Fraunces uses static per-weight TTFs and doesn't need variation settings. */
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
        Font(Res.font.fraunces_400, weight = FontWeight.Normal),
        Font(Res.font.fraunces_500, weight = FontWeight.Medium),
        Font(Res.font.fraunces_600, weight = FontWeight.SemiBold),
        Font(Res.font.fraunces_700, weight = FontWeight.Bold),
        Font(Res.font.fraunces_italic_400, weight = FontWeight.Normal, style = FontStyle.Italic),
        Font(Res.font.fraunces_italic_500, weight = FontWeight.Medium, style = FontStyle.Italic),
        Font(Res.font.fraunces_italic_600, weight = FontWeight.SemiBold, style = FontStyle.Italic),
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
