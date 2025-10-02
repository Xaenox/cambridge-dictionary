package error.domain

open class ApplicationError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    val displayMessage: String = message
}

class UnAuthorizedError(message: String, throwable: Throwable? = null) :
    ApplicationError(message, throwable)

class ApiError(message: String, cause: Throwable? = null) : ApplicationError(message, cause)

class ThirdPartyError(message: String, cause: Throwable? = null) : ApplicationError(message, cause)

class GoogleCredentialsNotFoundError(message: String = "No Google account found on device", cause: Throwable? = null) : ApplicationError(message, cause)

fun Throwable.toAnalyticsInfo() = "${this::class.simpleName} \n ${this.message}"