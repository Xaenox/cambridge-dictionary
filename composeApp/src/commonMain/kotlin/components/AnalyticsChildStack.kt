package components

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.Child
import com.arkivanov.decompose.extensions.compose.experimental.stack.ChildStack
import com.arkivanov.decompose.extensions.compose.experimental.stack.animation.StackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.ChildStack as DecomposeChildStack
import com.arkivanov.decompose.value.Value
import root.RootComponent
import utils.AnalyticsScreenProvider

/**
 * A wrapper around ChildStack that automatically tracks screen view analytics
 * for components implementing AnalyticsScreenProvider interface.
 */
@Composable
fun AnalyticsChildStack(
    stack: Value<DecomposeChildStack<*, RootComponent.Child>>,
    analytics: AnalyticsTracker,
    modifier: Modifier = Modifier,
    animation: StackAnimation<Any, RootComponent.Child>? = null,
    content: @Composable AnimatedVisibilityScope.(child: Child.Created<Any, RootComponent.Child>) -> Unit
) {
    val childStack by stack.subscribeAsState()

    // Track screen view when active child changes
    LaunchedEffect(childStack.active.instance) {
        val activeChild = childStack.active.instance
        val component = getComponentFromChild(activeChild)

        if (component is AnalyticsScreenProvider) {
            AnalyticsEvents.trackScreenView(analytics, component.getScreenName())
        }
    }

    // Delegate to original ChildStack
    ChildStack(
        stack = stack,
        modifier = modifier,
        animation = animation,
        content = content
    )
}

/**
 * Extracts the component instance from a RootComponent.Child
 */
private fun getComponentFromChild(child: RootComponent.Child): Any? {
    return when (child) {
        is RootComponent.Child.Home -> child.component
        is RootComponent.Child.Favorites -> child.component
        is RootComponent.Child.Settings -> child.component
        is RootComponent.Child.Search -> child.component
        is RootComponent.Child.WordDetails -> child.component
        is RootComponent.Child.Auth -> child.component
        is RootComponent.Child.Paywall -> child.component
        is RootComponent.Child.Notifications -> child.component
        is RootComponent.Child.ManageAccount -> child.component
        is RootComponent.Child.SplashScreen -> child.component
        is RootComponent.Child.Onboarding -> child.component
        is RootComponent.Child.Feedback -> child.component
    }
}
