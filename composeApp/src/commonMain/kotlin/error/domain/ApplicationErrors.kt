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

// Network errors
class NetworkError(
    message: String = "Network error",
    cause: Throwable? = null
) : ApplicationError(message, cause)

class NoInternetError(
    message: String = "No internet connection",
    cause: Throwable? = null
) : ApplicationError(message, cause)

class DnsResolutionError(
    message: String = "Unable to connect to server",
    cause: Throwable? = null
) : ApplicationError(message, cause)

fun Throwable.toAnalyticsInfo() = "${this::class.simpleName} \n ${this.message}"

/**
 * Check if throwable is a network connectivity error
 */
fun Throwable.isNetworkError(): Boolean {
    val name = this::class.simpleName ?: ""
    val causeName = this.cause?.let { it::class.simpleName } ?: ""
    val networkExceptions = listOf(
        "ConnectException",
        "SocketTimeoutException",
        "SocketException",
        "NoRouteToHostException",
        "ConnectTimeoutException",
        "HttpRequestTimeoutException"
    )
    return networkExceptions.any { name.contains(it) || causeName.contains(it) }
}

/**
 * Check if throwable is a DNS resolution error
 */
fun Throwable.isDnsError(): Boolean {
    val name = this::class.simpleName ?: ""
    val causeName = this.cause?.let { it::class.simpleName } ?: ""
    val dnsExceptions = listOf(
        "UnknownHostException",
        "UnresolvedAddressException",
        "GaiException"
    )
    return dnsExceptions.any { name.contains(it) || causeName.contains(it) }
}

/**
 * Check if error is retryable (network or DNS issues)
 */
fun Throwable.isRetryable(): Boolean = isNetworkError() || isDnsError()