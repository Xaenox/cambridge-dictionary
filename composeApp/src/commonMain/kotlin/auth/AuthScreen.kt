package auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.Button
import components.TextField
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonSize
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QTextField
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

@Composable
fun AuthScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val state = component.state.subscribeAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(Quire.spacing.s6)
    ) {
        QButton(
            onClick = { component.onCloseClicked() },
            variant = QButtonVariant.Icon,
            leadingIcon = QIcons.Cross,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = Quire.spacing.s2),
            content = {},
        )
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height((Quire.spacing.s9 - Quire.spacing.s1)))

            Text(
                text = String(AppStrings.auth.welcome),
                style = Quire.typography.titleL,
                color = Quire.colors.ink,
                modifier = Modifier
                    .padding(bottom = Quire.spacing.s6)
                    .align(Alignment.CenterHorizontally)
            )

            AuthValueTextField(
                textField = state.value.login,
                onValueChange = { component.onLoginChanged(it) },
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(Quire.spacing.s4))

            AuthValueTextField(
                textField = state.value.password,
                onValueChange = { component.onPasswordChanged(it) },
                keyboardType = KeyboardType.Password
            )

            Spacer(Modifier.height(Quire.spacing.s7))
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            AuthButton(
                button = state.value.mainButton.copy(
                    isEnabled = state.value.isFormValid,
                    action = { component.onLoginClicked() }
                ),
                variant = QButtonVariant.Primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Quire.spacing.s4),
            )

            // Show Google button only if Google auth is available
            if (state.value.isGoogleAuthAvailable) {
                AuthButton(
                    button = state.value.googleButton.copy(
                        action = { component.onGoogleAuthClicked() }
                    ),
                    variant = QButtonVariant.Secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Quire.spacing.s2),
                ) {
                    Text(
                        String(state.value.googleButton.text),
                        style = Quire.typography.label,
                    )
                }
            }

            QButton(
                onClick = { if (state.value.isSignIn) component.onSignUpClicked() else component.onSignInClicked() },
                variant = QButtonVariant.Ghost,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    if (state.value.isSignIn) String(AppStrings.auth.switchToSignUp) else String(AppStrings.auth.switchToSignIn),
                    style = Quire.typography.label,
                )
            }
        }

        // Show Google Auth Fallback BottomSheet
        if (state.value.showGoogleFallbackSheet) {
            GoogleAuthFallbackBottomSheet(
                onOpenDeviceSettings = { component.onOpenDeviceSettings() },
                onSwitchToEmailAuth = { component.onSwitchToEmailAuth() },
                onDismiss = { component.onDismissGoogleFallbackSheet() }
            )
        }
    }
}

@Composable
private fun AuthButton(
    button: Button,
    modifier: Modifier = Modifier,
    variant: QButtonVariant = QButtonVariant.Primary,
    content: @Composable (RowScope.() -> Unit)? = null
) {
    QButton(
        onClick = button.action,
        modifier = modifier,
        variant = variant,
        enabled = button.isEnabled,
        loading = button.isLoading,
        size = QButtonSize.Large,
    ) {
        if (content != null) {
            content()
        } else {
            Text(String(button.text), style = Quire.typography.label)
        }
    }
}

@Composable
fun AuthValueTextField(
    textField: TextField,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType
) {
    QTextField(
        value = textField.text,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = textField.label,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = textField.error != null,
        errorText = textField.error,
    )
}
