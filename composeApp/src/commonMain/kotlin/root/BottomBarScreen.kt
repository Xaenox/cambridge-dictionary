package root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import dev.xaenox.uilib.components.icons.*
import localization.AppStrings
import localization.String

@Composable
fun BottomBarWithAnimation(
    state: RootComponent.RootState,
    modifier: Modifier = Modifier.Companion,
) {
    AnimatedVisibility(
        visible = state.isBottomBarEnabled,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
        BottomAppBar(
            modifier = modifier,
            windowInsets = WindowInsets(0, 0, 0, 0),
            actions = {
                BottomBarItems(state)
            }
        )
    }
}

@Composable
private fun RowScope.BottomBarItems(
    state: RootComponent.RootState,
) {
    state.bottomElements.forEachIndexed { index, screensBottom ->
        NavigationBarItem(
            icon = {
                BottomBarIconByName(screensBottom)
            },
            label = {
                Text(
                    text = getLocalizedBottomBarTitle(screensBottom.name),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Light
                )
            },
            selected = screensBottom.isSelected,
            onClick = {
                screensBottom.openScreen()
            },
        )
    }
}

@Composable
private fun getLocalizedBottomBarTitle(name: String): String {
    return when (name) {
        "Home" -> String(AppStrings.navigation.home)
        "Favorites" -> String(AppStrings.navigation.favorites)
        "Settings" -> String(AppStrings.navigation.settings)
        else -> name
    }
}

@Composable
private fun BottomBarIconByName(screensBottom: BottomBarElement) {
    val contentDescription = getLocalizedBottomBarTitle(screensBottom.name)
    when (screensBottom.name) {
        "Home" -> Icon(
            if (screensBottom.isSelected) HomeSelected else Home,
            contentDescription = contentDescription
        )

        "Favorites" -> Icon(
            if (screensBottom.isSelected) FavoritesSelected else Favorites,
            contentDescription = contentDescription
        )

        "Settings" -> Icon(
            if (screensBottom.isSelected) SettingsSelected else Settings,
            contentDescription = contentDescription
        )
    }
}