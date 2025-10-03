package auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.Button
import components.TextField
import localization.AppStrings
import localization.String

@Composable
fun AuthScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val state = component.state.subscribeAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(
            onClick = { component.onCloseClicked() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = String(AppStrings.accessibility.close),
                tint = Color.Black
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(60.dp))

            Text(
                text = String(AppStrings.auth.welcome),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )

            AuthValueTextField(
                textField = state.value.login,
                onValueChange = { component.onLoginChanged(it) },
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(16.dp))

            AuthValueTextField(
                textField = state.value.password,
                onValueChange = { component.onPasswordChanged(it) },
                keyboardType = KeyboardType.Password
            )

            Spacer(Modifier.height(32.dp))
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            AuthButton(
                button = state.value.mainButton.copy(
                    isEnabled = state.value.isFormValid,
                    action = { component.onLoginClicked() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            )

            // Show Google button only if Google auth is available
            if (state.value.isGoogleAuthAvailable) {
                AuthButton(
                    button = state.value.googleButton.copy(
                        action = { component.onGoogleAuthClicked() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(26, 125, 229))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
//                        Image(
//                            IconGoogle,
//                            contentDescription = "Google Icon",
//                            modifier = Modifier
//                                .padding(end = 16.dp)
//                        )
                        Text(
                            String(state.value.googleButton.text),
                            color = Color.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }

//            AuthButton(
//                button = state.value.appleButton.copy(
//                    action = { component.onAppleAuthClicked() }
//                ),
//                modifier = Modifier.fillMaxWidth(),
//                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
//            ) {
//                Row(
//                    horizontalArrangement = Arrangement.Center,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Image(IconApple, contentDescription = "Apple Icon")
//                    Text(
//                        state.value.appleButton.text,
//                        color = Color.Black,
//                        fontSize = 16.sp
//                    )
//                }
//            }


            TextButton(
                onClick = { if (state.value.isSignIn) component.onSignUpClicked() else component.onSignInClicked() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (state.value.isSignIn) String(AppStrings.auth.switchToSignUp) else String(AppStrings.auth.switchToSignIn),
                    color = Color.Black,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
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
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable (() -> Unit)? = null
) {
    Button(
        onClick = button.action,
        enabled = button.isEnabled && !button.isLoading,
        colors = colors,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        if (button.isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(24.dp)
            )
        } else {
            content?.invoke() ?: Text(
                String(button.text),
                color = Color.White,
                fontSize = 16.sp
            )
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
    Column {
        TextField(
            value = textField.text,
            onValueChange = onValueChange,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            label = { Text(textField.label) },
            placeholder = {
                Text(
                    text = textField.label,
                    fontSize = 16.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                disabledContainerColor = Color.Gray.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.Gray.copy(alpha = 0.1f),
                focusedContainerColor = Color.Gray.copy(alpha = 0.1f)
            ),
            isError = textField.error != null,
            modifier = modifier.fillMaxWidth()
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
        )

        if (textField.error != null) {
            Text(
                text = textField.error,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

