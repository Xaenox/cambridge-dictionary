package components

import error.domain.ErrorHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import localization.StringDesc
import utils.safeLaunch

data class TextField(
    val text: String,
    val label: String,
    val error: String? = null,
    val minLength: Int = 0,
) {
    val isValid: Boolean
        get() = text.length >= minLength && error == null
}

data class Button(
    val text: StringDesc,
    val isLoading: Boolean = false,
    val isEnabled: Boolean = true,
    val shouldCloseKeyboard: Boolean = false,
    val action: () -> Unit = {}
) {
    val state: State
        get() = when {
            isLoading -> State.Loading
            isEnabled -> State.Enabled
            else -> State.Disabled
        }

    enum class State {
        Enabled, Disabled, Loading
    }


}

suspend fun runWithLoading(
    buttonState: MutableStateFlow<Button>,
    block: suspend () -> Unit
) {
    try {
        if (buttonState.value.isLoading) return

        val loadingButton = buttonState.value.copy(isLoading = true)
        buttonState.emit(loadingButton)
        block()
        val loadedButton = buttonState.value.copy(isLoading = false)
        buttonState.emit(loadedButton)
    } finally {
        val loadedButton = buttonState.value.copy(isLoading = false)
        buttonState.emit(loadedButton)
    }
}

fun CoroutineScope.launchWithLoading(
    buttonState: MutableStateFlow<Button>,
    block: suspend () -> Unit
) {
    launch {
        runWithLoading(buttonState, block)
    }
}

fun CoroutineScope.safeLaunchWithLoading(
    buttonState: MutableStateFlow<Button>,
    errorHandler: ErrorHandler? = null,
    block: suspend () -> Unit
) {
    safeLaunch(errorHandler = errorHandler) {
        runWithLoading(buttonState, block)
    }
}