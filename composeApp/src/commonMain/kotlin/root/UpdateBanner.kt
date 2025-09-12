package root

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import components.UpdateBanner
import update.UpdateComponent

@Composable
fun UpdateBanner(
    updateState: UpdateComponent.State,
    component: RootComponent,
    modifier: Modifier = Modifier.Companion
) {
    UpdateBanner(
        modifier = modifier,
        isVisible = updateState.isVisible,
        title = updateState.updateInfo?.title ?: "New Version Available!",
        message = updateState.updateInfo?.message
            ?: "A new version of the app is available.\nYou can update now.",
        onUpdateClicked = { component.updateComponent.onUpdateClicked() },
        onDismiss = { component.updateComponent.onDismiss() },
    )
}