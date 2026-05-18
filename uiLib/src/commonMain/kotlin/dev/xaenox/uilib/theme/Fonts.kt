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

private fun weightVariation(weight: FontWeight) =
    FontVariation.Settings(FontVariation.weight(weight.weight))

@Composable
fun rememberQuireFonts(): QuireFonts {
    val serif = FontFamily(
        Font(Res.font.fraunces_var, weight = FontWeight.Normal, variationSettings = weightVariation(FontWeight.Normal)),
        Font(Res.font.fraunces_var, weight = FontWeight.Medium, variationSettings = weightVariation(FontWeight.Medium)),
        Font(Res.font.fraunces_var, weight = FontWeight.SemiBold, variationSettings = weightVariation(FontWeight.SemiBold)),
        Font(Res.font.fraunces_var, weight = FontWeight.Bold, variationSettings = weightVariation(FontWeight.Bold)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Normal, style = FontStyle.Italic, variationSettings = weightVariation(FontWeight.Normal)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.Medium, style = FontStyle.Italic, variationSettings = weightVariation(FontWeight.Medium)),
        Font(Res.font.fraunces_italic_var, weight = FontWeight.SemiBold, style = FontStyle.Italic, variationSettings = weightVariation(FontWeight.SemiBold)),
    )
    val sans = FontFamily(
        Font(Res.font.inter_var, weight = FontWeight.Normal, variationSettings = weightVariation(FontWeight.Normal)),
        Font(Res.font.inter_var, weight = FontWeight.Medium, variationSettings = weightVariation(FontWeight.Medium)),
        Font(Res.font.inter_var, weight = FontWeight.SemiBold, variationSettings = weightVariation(FontWeight.SemiBold)),
        Font(Res.font.inter_var, weight = FontWeight.Bold, variationSettings = weightVariation(FontWeight.Bold)),
    )
    val mono = FontFamily(
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Normal, variationSettings = weightVariation(FontWeight.Normal)),
        Font(Res.font.jetbrains_mono_var, weight = FontWeight.Medium, variationSettings = weightVariation(FontWeight.Medium)),
    )
    return remember { QuireFonts(serif, sans, mono) }
}

@Immutable
data class QuireFonts(
    val serif: FontFamily,
    val sans: FontFamily,
    val mono: FontFamily,
)