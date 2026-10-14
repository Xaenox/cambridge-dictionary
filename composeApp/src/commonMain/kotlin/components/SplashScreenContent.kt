package components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.app_icon
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.theme.Quire
import org.jetbrains.compose.resources.painterResource
import update.UpdateInfo
import localization.AppStrings
import localization.String

@Composable
fun SplashScreenContent(
    component: SplashScreenComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.subscribeAsState()

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when (val currentState = state) {
            is SplashScreenComponent.State.Loading -> {
                LoadingContent()
            }

            is SplashScreenComponent.State.UpdateRequired -> {
                UpdateRequiredContent(
                    updateInfo = currentState.updateInfo,
                    onUpdateClicked = component::onUpdateClicked
                )
            }

            is SplashScreenComponent.State.Completed -> {
                // This state is transient, show loading while navigating
                LoadingContent()
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = String(AppStrings.accessibility.appLogo),
            modifier = Modifier.size(Quire.dimensions.splashIllustration)
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        QLoadingIndicator()
    }
}

@Composable
private fun UpdateRequiredContent(
    updateInfo: UpdateInfo,
    onUpdateClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Quire.spacing.s6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = String(AppStrings.accessibility.appLogo),
            modifier = Modifier.size(Quire.dimensions.illustration)
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s8))

        Text(
            text = updateInfo.title,
            style = Quire.typography.titleL,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        Text(
            text = updateInfo.message,
            style = Quire.typography.bodyL,
            color = Quire.colors.inkSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = Quire.spacing.s4)
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        DictionaryButton(
            text = updateInfo.buttonText,
            onClick = onUpdateClicked,
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        Text(
            text = String(AppStrings.splash.version(updateInfo.currentVersion)),
            style = Quire.typography.label,
            color = Quire.colors.inkMuted
        )
    }
}
