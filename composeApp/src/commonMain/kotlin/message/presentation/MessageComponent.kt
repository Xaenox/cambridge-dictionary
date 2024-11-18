package message.presentation

import com.arkivanov.decompose.ComponentContext
import message.domain.Message
import message.domain.MessageInteractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import utils.componentScope
import utils.safeLaunch

interface MessageComponent {
    val state: StateFlow<State>

    sealed interface State {
        data class Showing(val message: Message) : State
        data object NotShowing : State
    }
}

class FakeMessageComponent : MessageComponent {
    override val state: StateFlow<MessageComponent.State> =
        MutableStateFlow(MessageComponent.State.Showing(Message("Test message")))

}

class DefaultMessageComponent(
    componentContext: ComponentContext,
    messageInteractor: MessageInteractor,
) :
    ComponentContext by componentContext, MessageComponent {

    private val messages: Flow<Message> = messageInteractor.messages.receiveAsFlow()

    override val state: MutableStateFlow<MessageComponent.State> =
        MutableStateFlow(MessageComponent.State.NotShowing)

    init {
        componentScope.safeLaunch {
            var showMessageJob: Job? = null
            messages.collectLatest {
                coroutineScope {
                    showMessageJob?.cancel()
                    showMessageJob = safeLaunch { showMessage(it) }
                    showMessageJob?.join()
                }
            }
        }
    }

    private suspend fun showMessage(message: Message) {
        state.emit(MessageComponent.State.Showing(message))
        dismissWithDelay(5000L)
    }

    private suspend fun dismissWithDelay(millis: Long) {
        withContext(Dispatchers.IO) {
            delay(millis)
        }
        dismissMessage()
    }

    private suspend fun dismissMessage() {
        state.emit(MessageComponent.State.NotShowing)
    }
}