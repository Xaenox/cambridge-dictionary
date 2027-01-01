package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class QuireTypography(
    val display: TextStyle,
    val headword: TextStyle,
    val titleL: TextStyle,
    val titleM: TextStyle,
    val titleS: TextStyle,
    val bodyL: TextStyle,
    val body: TextStyle,
    val bodyItalic: TextStyle,
    val label: TextStyle,
    val caps: TextStyle,
    val mono: TextStyle,
    val definition: TextStyle,
    val example: TextStyle,
) {
    companion object {
        fun default(fonts: QuireFonts): QuireTypography = QuireTypography(
            definition = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 30.sp,
            ),
            example = TextStyle(
                fontFamily = fonts.serif,
                fontStyle = FontStyle.Italic,
                fontSize = 16.sp,
                lineHeight = 25.sp,
            ),
            display = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 56.sp,
                lineHeight = (56 * 1.02f).sp,
                letterSpacing = (-1.6 / 56).em,
            ),
            headword = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 40.sp,
                lineHeight = (40 * 1.05f).sp,
                letterSpacing = (-1.1 / 40).em,
            ),
            titleL = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = (32 * 1.1f).sp,
                letterSpacing = (-0.6 / 32).em,
            ),
            titleM = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = (22 * 1.15f).sp,
                letterSpacing = (-0.3 / 22).em,
            ),
            titleS = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = (18 * 1.25f).sp,
                letterSpacing = (-0.2 / 18).em,
            ),
            bodyL = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = (16 * 1.55f).sp,
            ),
            body = TextStyle(
                fontFamily = fonts.sans,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = (14 * 1.55f).sp,
            ),
            bodyItalic = TextStyle(
                fontFamily = fonts.serif,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                fontSize = 14.5f.sp,
                lineHeight = (14.5f * 1.5f).sp,
            ),
            label = TextStyle(
                fontFamily = fonts.sans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = (13 * 1.2f).sp,
            ),
            caps = TextStyle(
                fontFamily = fonts.serif,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5f.sp,
                lineHeight = 11.5f.sp,
                letterSpacing = (2.5 / 11.5).em,
                fontFeatureSettings = "smcp",
            ),
            mono = TextStyle(
                fontFamily = fonts.mono,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5f.sp,
                lineHeight = (12.5f * 1.4f).sp,
            ),
        )
    }
}

val LocalQuireTypography = staticCompositionLocalOf<QuireTypography> {
    error("QuireTypography not provided — wrap with QuireTheme")
}
