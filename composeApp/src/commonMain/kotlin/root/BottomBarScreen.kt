package root

import dev.xaenox.uilib.theme.Quire
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import dev.xaenox.uilib.components.QBottomBar
import dev.xaenox.uilib.components.QBottomBarItem
import dev.xaenox.uilib.icons.QIcons
import localization.AppStrings
import localization.String

@Composable
fun BottomBarWithAnimation(
    state: RootComponent.RootState,
    modifier: Modifier = Modifier.Companion,
) {
    // Resolve localized labels up front (composable) so the item mapping below stays free
    // of @Composable calls.
    val homeLabel = String(AppStrings.navigation.home)
    val favoritesLabel = String(AppStrings.navigation.favorites)
    val settingsLabel = String(AppStrings.navigation.settings)

    AnimatedVisibility(
        visible = state.isBottomBarEnabled,
        enter = slideInVertically(animationSpec = Quire.motion.offsetSpec, initialOffsetY = { it }),
        exit = slideOutVertically(animationSpec = Quire.motion.offsetSpec, targetOffsetY = { it })
    ) {
        QBottomBar(
            modifier = modifier,
            items = state.bottomElements.map { element ->
                val (icon, selectedIcon) = bottomBarIcons(element.name)
                QBottomBarItem(
                    key = element.name,
                    icon = icon,
                    selectedIcon = selectedIcon,
                    label = when (element.name) {
                        "Home" -> homeLabel
                        "Favorites" -> favoritesLabel
                        "Settings" -> settingsLabel
                        else -> element.name
                    },
                    selected = element.isSelected,
                    onClick = { element.openScreen() },
                )
            },
        )
    }
}

private fun bottomBarIcons(name: String): Pair<ImageVector, ImageVector> = when (name) {
    "Home" -> QIcons.Home to QIcons.HomeSelected
    "Favorites" -> QIcons.Favorites to QIcons.FavoritesSelected
    "Settings" -> QIcons.Settings to QIcons.SettingsSelected
    else -> QIcons.Home to QIcons.HomeSelected
}
