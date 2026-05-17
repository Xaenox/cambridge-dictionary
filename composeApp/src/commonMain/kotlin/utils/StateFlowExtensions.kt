package utils

import kotlinx.coroutines.flow.MutableStateFlow

suspend fun MutableStateFlow<Boolean>.withLoading(block: suspend () -> Unit) {
    value = true
    try {
        block()
    } finally {
        value = false
    }
}
