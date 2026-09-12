package error.domain

import message.domain.Message
import message.domain.MessageInteractor
import utils.Logger

class ErrorHandler(
    private val defaultErrorConvertor: ErrorConvertor,
    private val messageInteractor: MessageInteractor,
    private val errorTracker: ErrorTracker,
) {

    suspend fun handle(
        throwable: Throwable,
        tag: String? = "ErrorHandler",
        errorConvertor: ErrorConvertor = defaultErrorConvertor,
        showError: Boolean = true
    ) {
        logError(tag, throwable)
        errorTracker.trackError(tag, throwable)
        val error = errorConvertor.convert(throwable)
        if (showError) {
            val message = Message(error.displayMessage)
            messageInteractor.sendMessage(message)
        }
    }

    private fun logError(tag: String?, throwable: Throwable) {
        Logger.e("Handled error", tag, throwable)
    }
}

suspend inline fun <reified T : Any> Any.safeRequest(
    errorHandler: ErrorHandler? = null,
    crossinline block: suspend () -> T
): Result<T> {
    return try {
        Result.success(block())
    } catch (e: Exception) {
        errorHandler?.handle(e, this::class.simpleName)
        Result.failure(e)
    }
}