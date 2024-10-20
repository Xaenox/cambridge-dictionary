package root


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import auth.AuthScreen
import com.arkivanov.decompose.extensions.compose.stack.Children
import components.icons.Favorites
import components.icons.FavoritesSelected
import components.icons.Home
import components.icons.HomeSelected
import components.icons.Settings
import components.icons.SettingsSelected
import favorites.FavoritesContent
import home.HomeContent
import search.SearchContent
import settings.SettingsContent
import word.WordDetailsContent

@Composable
fun RootScreen(component: RootComponent, modifier: Modifier = Modifier) {
    var selectedItem by remember { mutableIntStateOf(0) }
    var isBottomBarHidden by remember { mutableIntStateOf(0) }
    val screens by remember {
        mutableStateOf(
            listOf(
                BottomSheetElement("Home", component::openHome, true),
                BottomSheetElement("Favorites", component::openFavorites, false),
                BottomSheetElement("Settings", component::openSettings, false),
            )
        )
    }
    Scaffold(
        bottomBar = {
            if (isBottomBarHidden == 0)
                BottomAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    actions = {
                        screens.forEachIndexed { index, screensBottom ->
                            NavigationBarItem(
                                icon = {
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
                                },
                                label = {
                                    Text(
                                        text = screensBottom.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Light
                                    )
                                },
                                selected = selectedItem == index,
                                onClick = {
                                    // Move to RootComponent and bottom app bar state. Avoid logic in UI
                                    selectedItem = index
                                    screens.forEach { it.isSelected = false }
                                    screens[index].isSelected = true
                                    screensBottom.openScreen()
                                },
                            )
                        }
                    }
                )
        },
        content = { innerpadding ->
            Column(modifier = Modifier.padding(innerpadding)) {
                Children(
                    stack = component.childStack,
                    modifier = modifier.background(Color.White),
                ) {
                    when (val child = it.instance) {
                        is RootComponent.Child.Home -> {
                            HomeContent(child.component)
                            isBottomBarHidden = 0
                        }

                        is RootComponent.Child.Favorites -> {
                            FavoritesContent(child.component)
                            isBottomBarHidden = 0
                        }

                        is RootComponent.Child.Settings -> {
                            SettingsContent(child.component)
                            isBottomBarHidden = 0
                        }

                        is RootComponent.Child.Search -> {
                            SearchContent(child.component)
                            isBottomBarHidden = 0
                        }

                        is RootComponent.Child.WordDetails -> {
                            WordDetailsContent(child.component)
                            isBottomBarHidden = 1
                        }

                        is RootComponent.Child.Auth -> {
                            AuthScreen(child.component)
                            isBottomBarHidden = 1
                        }
                    }
                }
            }
        })

}