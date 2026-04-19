package feedback.presentation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import feedback.domain.SendFeedbackUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

interface FeedbackComponent {
    val state: Value<State>

    fun onMessageChanged(message: String)
    fun onSubmitClicked()
    fun onBackClicked()

    data class State(
        val message: String = "",
        val email: String = "",
        val isSending: Boolean = false,
        val error: String? = null,
        val isSuccess: Boolean = false
    )

    sealed interface Output {
        data object NavigateBack : Output
    }
}

class DefaultFeedbackComponent(
    componentContext: ComponentContext,
    private val sendFeedbackUseCase: SendFeedbackUseCase,
    private val onOutput: (FeedbackComponent.Output) -> Unit
) : FeedbackComponent, ComponentContext by componentContext {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val _state = MutableValue(FeedbackComponent.State())
    override val state: Value<FeedbackComponent.State> = _state

    override fun onMessageChanged(message: String) {
        _state.value = _state.value.copy(message = message, error = null)
    }

    override fun onSubmitClicked() {
        val currentState = _state.value
        if (currentState.message.isBlank()) {
            _state.value = currentState.copy(error = "Message cannot be empty")
            return
        }

        _state.value = currentState.copy(isSending = true, error = null)

        scope.launch {
            try {
                sendFeedbackUseCase(
                    message = currentState.message,
                    email = currentState.email
                )
                _state.value = _state.value.copy(isSending = false, isSuccess = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value =
                    _state.value.copy(isSending = false, error = e.message ?: "Unknown error")
            }
        }
    }

    override fun onBackClicked() {
        onOutput(FeedbackComponent.Output.NavigateBack)
    }
}
