package error.domain

import utils.ErrorException


open class ErrorConvertor {
    suspend fun convert(t: Throwable): ApplicationError {
        return when (t) {
            is ApplicationError -> t
            is ErrorException -> ApiError(t.customErrorMessage, t.cause)
            else -> ApplicationError(t.message ?: "Default Error", t.cause)
        }
    }
}