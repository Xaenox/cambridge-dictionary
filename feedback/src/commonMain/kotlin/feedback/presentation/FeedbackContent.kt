package feedback.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackContent(
    component: FeedbackComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.subscribeAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedback & Support") },
                navigationIcon = {
                    IconButton(onClick = component::onBackClicked) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isSuccess) {
                SuccessState(component::onBackClicked)
            } else {
                FeedbackForm(state, component)
            }
        }
    }
}

@Composable
private fun ColumnScope.FeedbackForm(
    state: FeedbackComponent.State,
    component: FeedbackComponent
) {
    Text(
        modifier = Modifier.padding(bottom = 8.dp),
        text = "If you have any questions, feedback, or encounter any issues, please fill out the form below. We'll do our best to address it as soon as possible."
    )
    OutlinedTextField(
        value = state.message,
        onValueChange = component::onMessageChanged,
        label = { Text("Your Message") },
        modifier = Modifier.fillMaxWidth().height(150.dp),
        enabled = !state.isSending,
        isError = state.error != null
    )

    if (state.error != null) {
        Text(
            text = state.error,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }

    Text(
        modifier = Modifier,
        style = MaterialTheme.typography.bodyMedium,
        text = "After tapping the Send button, you will be redirected to your email application. Simply tap the send button in that app to submit your feedback to us."
    )

    Button(
        onClick = component::onSubmitClicked,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .fillMaxWidth(),
        enabled = !state.isSending && state.message.isNotBlank()
    ) {
        if (state.isSending) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text("Send")
        }
    }
}

@Composable
private fun SuccessState(onGoBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Thank you for your feedback!")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onGoBack) {
            Text("Go Back")
        }
    }
}

@Preview
@Composable
fun FeedbackContentPreview() {
    MaterialTheme {
        FeedbackContent(
            component = object : FeedbackComponent {
                override val state: Value<FeedbackComponent.State> = MutableValue(
                    FeedbackComponent.State(
                        message = "This is a test message",
                    )
                )

                override fun onMessageChanged(message: String) {}
                override fun onSubmitClicked() {}
                override fun onBackClicked() {}
            }
        )
    }
}

@Preview
@Composable
fun FeedbackContentSuccessPreview() {
    MaterialTheme {
        FeedbackContent(
            component = object : FeedbackComponent {
                override val state: Value<FeedbackComponent.State> = MutableValue(
                    FeedbackComponent.State(
                        isSuccess = true
                    )
                )

                override fun onMessageChanged(message: String) {}
                override fun onSubmitClicked() {}
                override fun onBackClicked() {}
            }
        )
    }
}

@Preview
@Composable
fun FeedbackContentErrorPreview() {
    MaterialTheme {
        FeedbackContent(
            component = object : FeedbackComponent {
                override val state: Value<FeedbackComponent.State> = MutableValue(
                    FeedbackComponent.State(
                        message = "Incomplete message",
                        error = "Message cannot be empty"
                    )
                )

                override fun onMessageChanged(message: String) {}
                override fun onSubmitClicked() {}
                override fun onBackClicked() {}
            }
        )
    }
}
