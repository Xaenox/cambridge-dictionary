package auth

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val state = component.state.subscribeAsState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )

            TextField(
                value = state.value.login,
                onValueChange = { component.onLoginChanged(it) },
                label = { Text("Email") },
                placeholder = { Text("Username") },
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color(0xFFEEEAF4),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp)
            )

            TextField(
                value = state.value.password,
                onValueChange = { component.onPasswordChanged(it) },
                label = { Text("Password") },
                placeholder = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                colors = TextFieldDefaults.textFieldColors(
                    containerColor = Color(0xFFEEEAF4),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp)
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
                onClick = { component.onSignUpClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8)),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp)
            ) {
                Text("Sign Up", color = Color.White, fontSize = 16.sp)
            }

            Button(
                onClick = { component.onGoogleAuthClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(56.dp)
            ) {
                Text("Continue with Google", color = Color.Black, fontSize = 16.sp)
            }

            Button(
                onClick = { component.onAppleAuthClicked() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Continue with Apple", color = Color.Black, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            TextButton(
                onClick = { component.onSignInClicked() },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Already have account? Sign In", color = Color.Black, fontSize = 14.sp)
            }

        }
    }
}
