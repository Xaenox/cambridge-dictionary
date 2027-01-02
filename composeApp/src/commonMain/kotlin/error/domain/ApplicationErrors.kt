package error.domain

open class ApplicationError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    val displayMessage: String = message
}

class UnAuthorizedError(message: String, throwable: Throwable? = null) :
    ApplicationError(message, throwable)

class ApiError(message: String, cause: Throwable? = null) : ApplicationError(message, cause)

class ThirdPartyError(message: String, cause: Throwable? = null) : ApplicationError(message, cause)

class GoogleCredentialsNotFoundError(message: String = "No Google account found on device", cause: Throwable? = null) : ApplicationError(message, cause)

class GoogleConfigurationError(
    message: String = "Google Sign-In configuration error",
    cause: Throwable? = null
) : ApplicationError(message, cause)

class GoogleUnsupportedError(
    message: String = "Google Sign-In not available on this device",
    cause: Throwable? = null
) : ApplicationError(message, cause)

class GoogleRetryableError(
    message: String = "Please try again",
    cause: Throwable? = null
) : ApplicationError(message, cause)

class UserCancelledException(
    message: String = "Cancelled by user",
    cause: Throwable? = null
) : ApplicationError(message, cause)

fun Throwable.toAnalyticsInfo() = "${this::class.simpleName} \n ${this.message}"

/**
 * The dictionary API answered with a non-2xx status.
 * [status] lets callers tell "word not found" (404) from server failures (5xx).
 */
class HttpStatusError(
    val status: Int,
    message: String = "Dictionary service error (HTTP $status)",
) : ApplicationError(message)
