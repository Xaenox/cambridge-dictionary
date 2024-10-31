package auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.icons.IconApple
import components.icons.IconGoogle

@Composable
fun AuthScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val state = component.state.subscribeAsState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(60.dp))

            Text(
                text = "Welcome",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )

            AuthValueTextField(
                value = state.value.login,
                onValueChange = { component.onLoginChanged(it) },
                placeholder = "Email",
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(16.dp))

            AuthValueTextField(
                value = state.value.password,
                onValueChange = { component.onPasswordChanged(it) },
                placeholder = "Password",
                keyboardType = KeyboardType.Password
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By continuing, you agree to our terms of service",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp
                )
                Checkbox(
                    checked = state.value.isTermsAccepted,
                    onCheckedChange = { component.onTermsAccepted(it) }
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Button(
                onClick = { component.onLoginClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(26, 125, 229)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp)
            ) {
                Text(
                    if (state.value.isSignIn) "Sign In" else "Sign Up",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }

            Button(
                onClick = { component.onGoogleAuthClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Image(
                    IconGoogle, contentDescription = "Google Icon",
                    modifier = Modifier.align(
                        Alignment.CenterVertically
                    )
                )
                Text(
                    "Continue with Google", color = Color.Black, fontSize = 16.sp,
                    modifier = Modifier.align(
                        Alignment.CenterVertically
                    )
                )
            }

            Button(
                onClick = { component.onAppleAuthClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Image(
                    IconApple,
                    contentDescription = "Apple Icon",
                    modifier = Modifier.align(
                        Alignment.CenterVertically
                    )
                )
                Text(
                    "Continue with Apple", color = Color.Black, fontSize = 16.sp,
                    modifier = Modifier.align(
                        Alignment.CenterVertically
                    )
                )
            }


            TextButton(
                onClick = { if (state.value.isSignIn) component.onSignUpClicked() else component.onSignInClicked() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (state.value.isSignIn) "New user? Sign Up" else "Already have account? Sign In",
                    color = Color.Black,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

        }
    }
}


@Composable
fun AuthValueTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        label = { Text(placeholder) },
        placeholder = {
            Text(
                text = placeholder,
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
        modifier = modifier.fillMaxWidth()
            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    )

}

