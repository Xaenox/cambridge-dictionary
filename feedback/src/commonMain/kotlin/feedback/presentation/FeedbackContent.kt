package feedback.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import dev.xaenox.uilib.components.*
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun FeedbackContent(component: FeedbackComponent, modifier: Modifier = Modifier) {
    val state by component.state.subscribeAsState()
    QScaffold(
        modifier = modifier,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(Quire.spacing.s3),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
            ) {
                QButton(onClick = component::onBackClicked, variant = QButtonVariant.Icon, leadingIcon = QIcons.Back, iconDescription = "Back") {}
                Text("Feedback & Support", style = Quire.typography.titleM, color = Quire.colors.ink)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(Quire.spacing.s4),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4),
        ) {
            if (state.isSuccess) SuccessState(component::onBackClicked)
            else FeedbackForm(state, component)
        }
    }
}

@Composable
private fun FeedbackForm(state: FeedbackComponent.State, component: FeedbackComponent) {
    Text(
        "If you have any questions, feedback, or encounter any issues, please fill out the form below.",
        style = Quire.typography.body,
        color = Quire.colors.ink,
    )
    QTextField(
        value = state.message,
        onValueChange = component::onMessageChanged,
        label = "Your Message",
        modifier = Modifier.fillMaxWidth(),
        minimumInputHeight = Quire.dimensions.feedbackFieldHeight,
        singleLine = false,
        enabled = !state.isSending,
        isError = state.error != null,
        errorText = state.error,
    )
    Text(
        "After tapping Send, you will be redirected to your email application. Send the email there to submit your feedback.",
        style = Quire.typography.body,
        color = Quire.colors.inkSecondary,
    )
    QButton(
        onClick = component::onSubmitClicked,
        modifier = Modifier.fillMaxWidth(),
        variant = QButtonVariant.Primary,
        size = QButtonSize.Large,
        enabled = state.message.isNotBlank(),
        loading = state.isSending,
    ) { Text("Send", style = Quire.typography.label) }
}

@Composable
private fun SuccessState(onGoBack: () -> Unit) {
    Text("Thank you for your feedback!", style = Quire.typography.titleM, color = Quire.colors.ink)
    QButton(onClick = onGoBack, size = QButtonSize.Large, modifier = Modifier.fillMaxWidth()) {
        Text("Go Back", style = Quire.typography.label)
    }
}

@Composable
private fun FeedbackPreview(state: FeedbackComponent.State, palette: QuirePalette) {
    QuireTheme(palette) {
        FeedbackContent(object : FeedbackComponent {
            override val state: Value<FeedbackComponent.State> = MutableValue(state)
            override fun onMessageChanged(message: String) {}
            override fun onSubmitClicked() {}
            override fun onBackClicked() {}
        })
    }
}

@Preview @Composable
fun FeedbackContentPreview() = FeedbackPreview(FeedbackComponent.State(message = "My feedback"), QuirePalette.Navy)

@Preview @Composable
fun FeedbackContentDarkPreview() = FeedbackPreview(FeedbackComponent.State(message = "My feedback"), QuirePalette.Ink)

@Preview @Composable
fun FeedbackContentSuccessPreview() = FeedbackPreview(FeedbackComponent.State(isSuccess = true), QuirePalette.Navy)

@Preview @Composable
fun FeedbackContentErrorPreview() = FeedbackPreview(FeedbackComponent.State(message = "My feedback", error = "Try again"), QuirePalette.Navy)

@Preview @Composable
fun FeedbackContentSendingPreview() = FeedbackPreview(FeedbackComponent.State(message = "My feedback", isSending = true), QuirePalette.Navy)
