package root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import dev.xaenox.uilib.components.QBottomBar
import dev.xaenox.uilib.components.QBottomBarItem
import dev.xaenox.uilib.components.icons.Favorites
import dev.xaenox.uilib.components.icons.FavoritesSelected
import dev.xaenox.uilib.components.icons.Home
import dev.xaenox.uilib.components.icons.HomeSelected
import dev.xaenox.uilib.components.icons.Settings
import dev.xaenox.uilib.components.icons.SettingsSelected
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
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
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
    "Home" -> Home to HomeSelected
    "Favorites" -> Favorites to FavoritesSelected
    "Settings" -> Settings to SettingsSelected
    else -> Home to HomeSelected
}
