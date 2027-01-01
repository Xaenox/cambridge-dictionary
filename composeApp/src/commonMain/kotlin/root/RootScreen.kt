@file:OptIn(ExperimentalSharedTransitionApi::class)

package root

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import dev.xaenox.uilib.components.QScaffold
import dev.xaenox.uilib.theme.Quire
import favorites.FavoritesContent
import feedback.presentation.FeedbackContent
import home.HomeContent
import home.HomeContentV2
import message.presentation.MessageComponent
import onboarding.OnboardingContent
import purchases.PaywallContent
import review.ReviewComponent
import search.SearchContent
import search.SearchContentV2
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
        Box(modifier.fillMaxSize().background(Quire.colors.bg).systemBarsPadding()) {
            UpdateRequiredContent(requiredUpdate, component.updateComponent::onUpdateClicked)
        }
        return
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Quire.colors.bg)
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
    QScaffold(
        modifier = modifier
            .fillMaxSize()
            .animateContentSize(animationSpec = Quire.motion.contentSizeSpec),
        topBar = {
            UpdateBanner(
                updateState,
                component,
                Modifier
                    .fillMaxWidth()
                    .background(Quire.colors.bg)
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
            val useV2Home = component.isHomeSearchV2Enabled
            if (component.childStack.active.instance is RootComponent.Child.SplashScreen) {
                AnalyticsChildStack(
                    stack = component.childStack,
                    analytics = component.analytics,
                    modifier = Modifier.background(Quire.colors.bg),
                    animation = stackAnimation()
                ) { childElement ->
                    ContentByChild(childElement, this@SharedTransitionLayout, this, useV2Home)
                }
            } else {
                AnalyticsChildStack(
                    stack = component.childStack,
                    analytics = component.analytics,
                    modifier = Modifier.background(Quire.colors.bg).navigationBarsPadding(),
                    animation = stackAnimation()
                ) { childElement ->
                    ContentByChild(childElement, this@SharedTransitionLayout, this, useV2Home)
                }
            }
        }
    }
}

@Composable
private fun ContentByChild(
    childElement: Child.Created<Any, RootComponent.Child>,
    scope: SharedTransitionScope,
    scope0: AnimatedVisibilityScope,
    useV2Home: Boolean,
) {
    when (val child = childElement.instance) {
        is RootComponent.Child.Home -> {
            if (useV2Home) {
                HomeContentV2(
                    child.component,
                    sharedTransitionScope = scope,
                    animatedVisibilityScope = scope0
                )
            } else {
                HomeContent(
                    child.component,
                    sharedTransitionScope = scope,
                    animatedVisibilityScope = scope0
                )
            }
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
            if (useV2Home) {
                SearchContentV2(
                    child.component,
                    sharedTransitionScope = scope,
                    animatedVisibilityScope = scope0
                )
            } else {
                SearchContent(
                    child.component,
                    sharedTransitionScope = scope,
                    animatedVisibilityScope = scope0
                )
            }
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
                    .background(Quire.colors.bg)
            )
        }

        is RootComponent.Child.Onboarding -> {
            OnboardingContent(
                component = child.component,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Quire.colors.bg),
                sharedTransitionScope = scope,
                animatedVisibilityScope = scope0
            )
        }

        is RootComponent.Child.Feedback -> FeedbackContent(component = child.component)
    }
}
