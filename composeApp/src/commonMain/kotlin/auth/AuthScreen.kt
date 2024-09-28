package auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@Composable
fun AuthScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val state = component.state.subscribeAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        TextField(
            value = state.value.login,
            onValueChange = { component.onLoginChanged(it) },
            label = { Text("Email") },
            placeholder = { Text("Username") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        TextField(
            value = state.value.password,
            onValueChange = { component.onPasswordChanged(it) },
            label = { Text("Password") },
            placeholder = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        TextButton(
            onClick = { component.onPasswordReset() },
            modifier = Modifier.padding(start = 24.dp)
        ) {
            Text("Forgot password?", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Lorem ipsum dolor sit amet", modifier = Modifier.padding(bottom = 4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Read more", color = Color.Gray)
            Checkbox(
                checked = state.value.isTermsAccepted,
                onCheckedChange = { component.onTermsAccepted(it) }
            )
        }
        Text(
            "By continuing, you agree to our terms of service",
            textAlign = TextAlign.Center,
            fontSize = 12.sp
        )

        Button(
            onClick = { component.onGoogleAuthClicked() },
            colors = buttonColors(containerColor = Color.LightGray),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text("Continue with Google")
        }

        Button(
            onClick = { component.onSignInClicked() },
            colors = buttonColors(containerColor = Color.Blue),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text("Log in", color = Color.White)
        }

        TextButton(onClick = { component.onSignUpClicked() }) {
            Text("New user? Sign Up", color = Color.Black)
        }
    }
}