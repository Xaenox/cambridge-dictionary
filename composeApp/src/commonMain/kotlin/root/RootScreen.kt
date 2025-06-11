@file:OptIn(ExperimentalSharedTransitionApi::class)

package root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import components.UpdateRequiredBanner
import components.ReviewPrompt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import auth.AuthScreen
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.experimental.stack.ChildStack
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.getValue
import components.icons.Favorites
import components.icons.FavoritesSelected
import components.icons.Home
import components.icons.HomeSelected
import components.icons.Settings
import components.icons.SettingsSelected
import favorites.FavoritesContent
import home.HomeContent
import message.presentation.MessageComponent
import purchases.PaywallContent
import search.SearchContent
import settings.ManageAccountContent
import settings.NotificationsScreen
import settings.SettingsContent
import word.WordDetailsContent
import components.SplashScreenContent

@ExperimentalDecomposeApi
@Composable
fun RootScreen(component: RootComponent, modifier: Modifier = Modifier) {
    val state = component.rootState.subscribeAsState()
    val messageState by component.messageComponent.state.collectAsState()
    val updateState by component.updateComponent.state.subscribeAsState()
    val reviewState by component.reviewComponent.state.subscribeAsState()
    val childStack by component.childStack.subscribeAsState()
    
    // Track child changes properly
    LaunchedEffect(childStack.active.instance) {
        component.onChildComponentChanged(childStack.active.instance)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (state.value.isBottomBarEnabled)
                    BottomAppBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        windowInsets = WindowInsets(0, 0, 0, 0),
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
                    Column(
                        modifier = Modifier
                            .padding(innerpadding)
                            .statusBarsPadding()
                    ) {
                        ChildStack(
                            stack = component.childStack,
                            modifier = modifier.background(Color.White),
                            animation = stackAnimation()
                        ) { childElement ->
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

                                is RootComponent.Child.Notifications -> NotificationsScreen(
                                    component = child.component,
                                )

                                is RootComponent.Child.Paywall -> PaywallContent(child.component)

                                is RootComponent.Child.ManageAccount -> {
                                    ManageAccountContent(child.component)
                                }
                                
                                is RootComponent.Child.SplashScreen -> {
                                    SplashScreenContent(child.component)
                                }
                            }
                        }
                    }
                }
            })

        AnimatedVisibility(
            visible = messageState is MessageComponent.State.Showing,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .navigationBarsPadding()
        ) {
            when (val msg = messageState) {
                is MessageComponent.State.Showing -> {
                    Surface(
                        modifier = Modifier
                            .padding(16.dp)
                            .padding(bottom = if (state.value.isBottomBarEnabled) 80.dp else 16.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 2.dp
                    ) {
                        Text(
                            text = msg.message.message,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is MessageComponent.State.NotShowing -> {}
            }
        }
        
        // Update Banner
        UpdateRequiredBanner(
            isVisible = updateState.updateInfo?.isUpdateRequired ?: false,
            isRequired = updateState.updateInfo?.isUpdateRequired ?: false,
            title = updateState.updateInfo?.title ?: "Update Required",
            message = updateState.updateInfo?.message ?: "A new version of the app is available. Please update to continue using the app.",
            buttonText = updateState.updateInfo?.buttonText ?: "Update Now",
            onUpdateClicked = { component.updateComponent.onUpdateClicked() },
            onNegativeClicked = { }
        )
        
        // Review Prompt
        ReviewPrompt(
            isVisible = reviewState.showReviewPrompt,
            onPositiveClicked = { component.reviewComponent.onReviewClicked() },
            onNegativeClicked = { component.reviewComponent.onNotNowClicked() },
            onDismissed = { component.reviewComponent.dismissReview() }
        )
    }
}
