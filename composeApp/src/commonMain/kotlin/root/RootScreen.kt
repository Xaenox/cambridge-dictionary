@file:OptIn(ExperimentalSharedTransitionApi::class)

package root

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import components.ReviewPrompt
import components.SplashScreenContent
import components.UpdateBanner
import components.icons.*
import favorites.FavoritesContent
import home.HomeContent
import message.presentation.MessageComponent
import purchases.PaywallContent
import search.SearchContent
import settings.ManageAccountContent
import settings.NotificationsScreen
import settings.SettingsContent
import word.WordDetailsContent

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color.White)
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .animateContentSize(animationSpec = tween(durationMillis = 300)),
            containerColor = Color.White,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                UpdateBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White),
                    isVisible = updateState.isVisible,
                    title = updateState.updateInfo?.title ?: "New Version Available!",
                    message = updateState.updateInfo?.message
                        ?: "A new version of the app is available.\nYou can update now.",
                    onUpdateClicked = { component.updateComponent.onUpdateClicked() },
                    onDismiss = { component.updateComponent.onDismiss() },
                )
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = state.value.isBottomBarEnabled,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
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
                }
            },
            content = { innerpadding ->
                SharedTransitionLayout(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    Column(
                        modifier = Modifier
                            .padding(innerpadding)
                    ) {
                        ChildStack(
                            stack = component.childStack,
                            modifier = Modifier.background(Color(0xFFF9F9F9)),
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
                                    SplashScreenContent(
                                        component = child.component,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFFF9F9F9))
                                    )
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

        // Review Prompt
        ReviewPrompt(
            isVisible = reviewState.showReviewPrompt,
            onPositiveClicked = { component.reviewComponent.onReviewClicked() },
            onNegativeClicked = { component.reviewComponent.onNotNowClicked() },
            onDismissed = { component.reviewComponent.dismissReview() }
        )
    }
}
