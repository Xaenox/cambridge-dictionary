package dev.xaenox.uilib.components

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.theme.Quire

object QDividerDefaults {
    /** Quire rules are hairlines — thinner than the Material 1.dp default. */
    val thickness: Dp = 0.5.dp
}

/**
 * Quire hairline rule — a thin alias over Material's [HorizontalDivider] carrying the
 * design-system weight and colour, so screens never import Material to draw a line.
 *
 * For the editorial section header with a rule and an optional action, use `QSectionDivider`.
 */
@Composable
fun QDivider(
    modifier: Modifier = Modifier,
    color: Color = Quire.colors.ruleSoft,
    thickness: Dp = QDividerDefaults.thickness,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color,
    )
}
