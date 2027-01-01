@file:OptIn(ExperimentalSharedTransitionApi::class)

package root

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import auth.AuthScreen
import com.arkivanov.decompose.Child
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.experimental.stack.ChildStack
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.active
import components.AnalyticsChildStack
import components.ReviewPrompt
import components.SplashScreenContent
import components.UpdateRequiredContent
import favorites.FavoritesContent
import home.HomeContent
import message.presentation.MessageComponent
import onboarding.OnboardingContent
import purchases.PaywallContent
import review.ReviewComponent
import search.SearchContent
import settings.ManageAccountContent
import settings.NotificationsScreen
import settings.SettingsContent
import update.UpdateComponent
import word.WordDetailsContent

@ExperimentalDecomposeApi
@Composable
fun RootScreen(component: RootComponent, modifier: Modifier = Modifier) {
    val state by component.rootState.subscribeAsState()
    val messageState by component.messageComponent.state.collectAsState()
    val updateState by component.updateComponent.state.subscribeAsState()
    val reviewState by component.reviewComponent.state.subscribeAsState()
    val childStack by component.childStack.subscribeAsState()

    // Track child changes properly
    LaunchedEffect(childStack.active.instance) {
        component.onChildComponentChanged(childStack.active.instance)
    }

    RootContent(modifier, updateState, component, state, messageState, reviewState)
}

@ExperimentalDecomposeApi
@Composable
private fun RootContent(
    modifier: Modifier,
    updateState: UpdateComponent.State,
    component: RootComponent,
    state: RootComponent.RootState,
    messageState: MessageComponent.State,
    reviewState: ReviewComponent.State
) {
    val requiredUpdate = updateState.updateInfo
    if (updateState.isBlocking && requiredUpdate != null) {
        Box(modifier.fillMaxSize().background(Color.White).systemBarsPadding()) {
            UpdateRequiredContent(requiredUpdate, component.updateComponent::onUpdateClicked)
        }
        return
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color.White)
    ) {
        MainScaffold(modifier, updateState, component, state)

        MessageWithAnimation(messageState, state)

        // Review Prompt
        ReviewPrompt(
            isVisible = reviewState.showReviewPrompt,
            onPositiveClicked = { component.reviewComponent.onReviewClicked() },
            onNegativeClicked = { component.reviewComponent.onNotNowClicked() },
            onDismissed = { component.reviewComponent.dismissReview() }
        )
    }
}

@Composable
@ExperimentalDecomposeApi
private fun MainScaffold(
    modifier: Modifier,
    updateState: UpdateComponent.State,
    component: RootComponent,
    state: RootComponent.RootState
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(animationSpec = tween(durationMillis = 300)),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            UpdateBanner(
                updateState,
                component,
                Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            )
        },
        bottomBar = {
            BottomBarWithAnimation(
                state,
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            )
        },
        content = { innerpadding ->
            ContentWithAnimation(
                innerpadding,
                component,
                Modifier
                    .fillMaxSize()
            )
        }
    )
}

@Composable
@ExperimentalDecomposeApi
private fun ContentWithAnimation(innerpadding: PaddingValues, component: RootComponent, modifier: Modifier = Modifier) {
    SharedTransitionLayout(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .padding(innerpadding)
        ) {
            if (component.childStack.active.instance is RootComponent.Child.SplashScreen) {
                AnalyticsChildStack(
                    stack = component.childStack,
                    analytics = component.analytics,
                    modifier = Modifier.background(Color(0xFFF9F9F9)),
                    animation = stackAnimation()
                ) { childElement ->
                    ContentByChild(childElement, this@SharedTransitionLayout, this)
                }
            } else {
                AnalyticsChildStack(
                    stack = component.childStack,
                    analytics = component.analytics,
                    modifier = Modifier.background(Color(0xFFF9F9F9)).navigationBarsPadding(),
                    animation = stackAnimation()
                ) { childElement ->
                    ContentByChild(childElement, this@SharedTransitionLayout, this)
                }
            }
        }
    }
}

@Composable
private fun ContentByChild(
    childElement: Child.Created<Any, RootComponent.Child>,
    scope: SharedTransitionScope,
    scope0: AnimatedVisibilityScope
) {
    when (val child = childElement.instance) {
        is RootComponent.Child.Home -> {
            HomeContent(
                child.component,
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }

        is RootComponent.Child.Favorites -> {
            FavoritesContent(
                child.component,
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }

        is RootComponent.Child.Settings -> {
            SettingsContent(child.component)
        }

        is RootComponent.Child.Search -> {
            SearchContent(
                child.component,
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }

        is RootComponent.Child.WordDetails -> {
            WordDetailsContent(
                child.component,
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }

        is RootComponent.Child.Auth -> {
            AuthScreen(child.component, modifier = Modifier)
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

        is RootComponent.Child.Onboarding -> {
            OnboardingContent(
                component = child.component,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9F9F9)),
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }
    }
}

