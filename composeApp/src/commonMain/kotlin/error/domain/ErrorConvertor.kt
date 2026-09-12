package error.domain

import utils.ErrorException


open class ErrorConvertor {
    suspend fun convert(t: Throwable): ApplicationError {
        return when {
            t is ApplicationError -> t
            t is ErrorException -> ApiError(t.customErrorMessage, t.cause)
            t.isDnsError() -> DnsResolutionError(cause = t)
            t.isNetworkError() -> NoInternetError(cause = t)
            else -> ApplicationError(t.message ?: "Default Error", t.cause)
        }
    }
}