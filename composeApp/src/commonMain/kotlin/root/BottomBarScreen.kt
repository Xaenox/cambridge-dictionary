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
import components.icons.*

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
                    text = screensBottom.name,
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
private fun BottomBarIconByName(screensBottom: BottomBarElement) {
    when (screensBottom.name) {
        "Home" -> Icon(
            if (screensBottom.isSelected) HomeSelected else Home,
            contentDescription = "Home"
        )

        "Favorites" -> Icon(
            if (screensBottom.isSelected) FavoritesSelected else Favorites,
            contentDescription = "Favorites"
        )

        "Settings" -> Icon(
            if (screensBottom.isSelected) SettingsSelected else Settings,
            contentDescription = "Settings"
        )
    }
}