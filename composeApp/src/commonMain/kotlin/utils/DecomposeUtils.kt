package utils

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnDestroy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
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

fun CoroutineScope.safeLaunch(dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate, block: suspend () -> Unit) = launch {
    try {
        block()
    } catch (e: Exception) {
        println(e.toString())
        println(e.stackTraceToString())
    }
}