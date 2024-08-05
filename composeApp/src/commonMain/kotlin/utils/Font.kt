package utils

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import cambridge_dictionary.composeapp.generated.resources.Newsreader_bold
import cambridge_dictionary.composeapp.generated.resources.Newsreader_medium
import cambridge_dictionary.composeapp.generated.resources.Newsreader_regular
import cambridge_dictionary.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.Font

@OptIn(ExperimentalResourceApi::class)
@Composable
fun NewsreaderFontFamily() = FontFamily(
    Font(Res.font.Newsreader_regular, weight = FontWeight.Normal),
    Font(Res.font.Newsreader_medium, weight = FontWeight.Medium),
    Font(Res.font.Newsreader_bold, weight = FontWeight.Bold)
)

@Composable
fun NewsreaderTypography(): Typography {
    val fontFamily = NewsreaderFontFamily()
    var newTypography = Typography()
    with(Typography()) {
        newTypography = copy(
            displayLarge = displayLarge.copy(fontFamily = fontFamily),
            displayMedium = displayMedium.copy(fontFamily = fontFamily),
            displaySmall = displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = titleLarge.copy(fontFamily = fontFamily),
            titleMedium = titleMedium.copy(fontFamily = fontFamily),
            titleSmall = titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = bodySmall.copy(fontFamily = fontFamily),
            labelLarge = labelLarge.copy(fontFamily = fontFamily),
            labelMedium = labelMedium.copy(fontFamily = fontFamily),
            labelSmall = labelSmall.copy(fontFamily = fontFamily)
        )
    }

    return newTypography
}