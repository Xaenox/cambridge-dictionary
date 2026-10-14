package dev.xaenox.uilib.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Semantic dimensions shared by screens; spacing between elements uses QuireSpacing. */
@Immutable
data class QuireDimensions(
    val rowChevronTravel: Dp = 3.dp,
    val hairline: Dp = 0.5.dp,
    val rule: Dp = 1.dp,
    val cardStroke: Dp = 1.5.dp,
    val buttonHeight: Dp = 40.dp,
    val largeButtonHeight: Dp = 52.dp,
    val icon: Dp = 24.dp,
    val compactIcon: Dp = 20.dp,
    val smallIcon: Dp = 16.dp,
    val largeIcon: Dp = 48.dp,
    val illustration: Dp = 120.dp,
    val splashIllustration: Dp = 200.dp,
    val favoriteDeleteHeight: Dp = 72.dp,
    val loadingHero: Dp = 72.dp,
    val bottomBarClearance: Dp = 80.dp,
    val feedbackFieldHeight: Dp = 160.dp,
    val skeletonShort: Dp = 80.dp,
    val skeletonMedium: Dp = 120.dp,
    val skeletonLong: Dp = 200.dp,
)
val LocalQuireDimensions = staticCompositionLocalOf { QuireDimensions() }
