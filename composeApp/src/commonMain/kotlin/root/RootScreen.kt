@file:OptIn(ExperimentalSharedTransitionApi::class)

package root


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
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
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.experimental.stack.ChildStack
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.PredictiveBackParams
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.plus
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.scale
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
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

@ExperimentalDecomposeApi
@Composable
fun RootScreen(component: RootComponent, modifier: Modifier = Modifier) {
    val state = component.rootState.subscribeAsState()
    Scaffold(
        bottomBar = {
            if (state.value.isBottomBarEnabled)
                BottomAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    actions = {
                        state.value.bottomElements.forEachIndexed { index, screensBottom ->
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
                                selected = screensBottom.isSelected,
                                onClick = {
                                    screensBottom.openScreen()
                                },
                            )
                        }
                    }
                )
        },
        content = { innerpadding ->
            SharedTransitionLayout {
                Column(modifier = Modifier.padding(innerpadding)) {
                    ChildStack(
                        stack = component.childStack,
                        modifier = modifier.background(Color.White),
                        animation = stackAnimation(
                            animator = fade() + scale(),
                        )
                    ) { childElement ->
                        component.onChildComponentChanged(childElement.instance)
                        when (val child = childElement.instance) {
                            is RootComponent.Child.Home -> {
                                HomeContent(
                                    child.component,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this
                                )
                            }

                            is RootComponent.Child.Favorites -> {
                                FavoritesContent(
                                    child.component,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this
                                )
                            }

                            is RootComponent.Child.Settings -> {
                                SettingsContent(child.component)
                            }

                            is RootComponent.Child.Search -> {
                                SearchContent(
                                    child.component,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this
                                )
                            }

                            is RootComponent.Child.WordDetails -> {
                                WordDetailsContent(
                                    child.component,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this
                                )
                            }

                            is RootComponent.Child.Auth -> {
                                AuthScreen(child.component)
                            }
                        }
                    }
                }
            }
        })

}