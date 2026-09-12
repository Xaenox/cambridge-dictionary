package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * The design-system tab selector: equal-width [tabs] over a hairline rule. The selected
 * tab tints to `accent` with an underline indicator; the rest stay `inkMuted`, easing
 * between states. Replaces Material's TabRow / Tab.
 */
@Composable
fun QTabRow(
    selectedIndex: Int,
    tabs: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val tint by animateColorAsState(
                    targetValue = if (selected) Quire.colors.accent else Quire.colors.inkMuted,
                    animationSpec = Quire.motion.stateColorSpec,
                    label = "qTabTint",
                )
                val indicator by animateColorAsState(
                    targetValue = if (selected) Quire.colors.accent else Color.Transparent,
                    animationSpec = Quire.motion.stateColorSpec,
                    label = "qTabIndicator",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .qClickable(
                            onClick = { onSelect(index) },
                            fade = false,
                            haptic = QHapticType.Tap,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        style = Quire.typography.label,
                        color = tint,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(indicator),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.edge)
    }
}

@Preview
@Composable
internal fun QTabRowPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Tabs") {
            QTabRow(
                selectedIndex = 1,
                tabs = listOf("Foundations", "Components", "Patterns"),
                onSelect = {},
            )
        }
    }
}

@Preview
@Composable
internal fun QTabRowPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Tabs") {
            QTabRow(
                selectedIndex = 0,
                tabs = listOf("Foundations", "Components", "Patterns"),
                onSelect = {},
            )
        }
    }
}
