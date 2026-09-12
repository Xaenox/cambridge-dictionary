package dev.xaenox.uilib.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.haptics.QHapticType
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One destination in a [QBottomBar]. */
data class QBottomBarItem(
    val key: String,
    val icon: ImageVector,
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val selectedIcon: ImageVector = icon,
)

/**
 * The design-system bottom navigation bar: a flat surface on `Quire.colors.bg` with a
 * hairline top rule, items spread evenly. The selected item tints to `accent`; the rest
 * stay `inkMuted`, easing between the two. Replaces Material's BottomAppBar / NavigationBar.
 *
 * Window-inset padding is left to the caller (parity with the previous zero-inset bar).
 */
@Composable
fun QBottomBar(
    items: List<QBottomBarItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Quire.colors.bg),
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = Quire.colors.edge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                QBottomBarItemView(item)
            }
        }
    }
}

@Composable
private fun RowScope.QBottomBarItemView(item: QBottomBarItem) {
    val c = Quire.colors
    val tint by animateColorAsState(
        targetValue = if (item.selected) c.accent else c.inkMuted,
        animationSpec = Quire.motion.stateColorSpec,
        label = "qBottomBarTint",
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .qClickable(
                onClick = item.onClick,
                fade = false,
                scaleOnPress = true,
                haptic = QHapticType.Tap,
            )
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (item.selected) item.selectedIcon else item.icon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = item.label,
            style = Quire.typography.label.copy(fontSize = 11.sp),
            color = tint,
        )
    }
}

@Preview
@Composable
internal fun QBottomBarPreviewLight() {
    PreviewScaffold(QuirePalette.Navy) {
        PreviewSection("Bottom bar") {
            QBottomBar(
                items = listOf(
                    QBottomBarItem("home", QIcons.Home, "Home", selected = true, onClick = {}),
                    QBottomBarItem("fav", QIcons.Star, "Favorites", selected = false, onClick = {}, selectedIcon = QIcons.StarFilled),
                    QBottomBarItem("settings", QIcons.Menu, "Settings", selected = false, onClick = {}),
                ),
            )
        }
    }
}

@Preview
@Composable
internal fun QBottomBarPreviewDark() {
    PreviewScaffold(QuirePalette.Ink) {
        PreviewSection("Bottom bar") {
            QBottomBar(
                items = listOf(
                    QBottomBarItem("home", QIcons.Home, "Home", selected = false, onClick = {}),
                    QBottomBarItem("fav", QIcons.Star, "Favorites", selected = true, onClick = {}, selectedIcon = QIcons.StarFilled),
                    QBottomBarItem("settings", QIcons.Menu, "Settings", selected = false, onClick = {}),
                ),
            )
        }
    }
}
