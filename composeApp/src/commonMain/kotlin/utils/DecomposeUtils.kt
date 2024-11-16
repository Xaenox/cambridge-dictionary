package utils

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import error.domain.ErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

typealias OnOutput<T> = (T) -> Unit
typealias Input<T> = SharedFlow<T>
typealias MutableInput<T> = MutableSharedFlow<T>

fun <T> MutableInput(): MutableInput<T> = MutableSharedFlow(
    replay = 0,
    extraBufferCapacity = 1,
    onBufferOverflow = BufferOverflow.DROP_OLDEST
)

val ComponentContext.componentScope: CoroutineScope
    get() = componentCoroutineScope()

fun ComponentContext.componentCoroutineScope(): CoroutineScope {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lifecycle.doOnDestroy {
        scope.cancel()
    }

    return scope
}

suspend fun safeRun(
    errorHandler: ErrorHandler? = null,
    showError: Boolean = true,
    finally: suspend () -> Unit = {},
    onException: suspend (e: Exception) -> Unit = {},
    block: suspend () -> Unit
) = try {
    block()
} catch (e: CancellationException) {
    Logger.w("coroutine was cancelled", tag = "CoroutineScope")
    throw e
} catch (e: Exception) {
    onException(e)
    errorHandler?.handle(e, "CoroutineScope", showError = showError)
} finally {
    finally()
}

fun CoroutineScope.safeLaunch(
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    errorHandler: ErrorHandler? = null,
    showError: Boolean = true,
    finally: suspend () -> Unit = {},
    onException: suspend (e: Exception) -> Unit = {},
    block: suspend () -> Unit
) = launch(dispatcher) {
    try {
        block()
    } catch (e: CancellationException) {
        Logger.w("${this.coroutineContext} was cancelled", tag = "CoroutineScope")
        throw e
    } catch (e: Exception) {
        onException(e)
        errorHandler?.handle(e, "CoroutineScope", showError = showError)
    } finally {
        finally()
    }
}

fun <T : Any> Flow<T>.asValue(componentContext: ComponentContext, initialValue: T): Value<T> {
    val value = MutableValue(initialValue)
    componentContext.componentScope.launch {
        collect { value.value = it }
    }
    return value
}

fun <T : Any> Value<T>.toStateFlow(): StateFlow<T> = ValueStateFlow(this)

private class ValueStateFlow<out T : Any>(private val source: Value<T>) : StateFlow<T> {

    override val value: T
        get() = source.value

    override val replayCache: List<T>
        get() = listOf(source.value)

    override suspend fun collect(collector: FlowCollector<T>): Nothing {
        val flow = MutableStateFlow(source.value)
        val disposable = source.subscribe { flow.value = it }

        try {
            flow.collect(collector)
        } finally {
            disposable.cancel()
        }
    }
}
