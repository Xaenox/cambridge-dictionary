package feedback.domain.exception

sealed class FeedbackException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class SendFailed(cause: Throwable) : FeedbackException("Failed to send feedback", cause)
    class InvalidData(message: String, cause: Throwable) : FeedbackException(message, cause)
    class ProviderUnavailable(message: String, cause: Throwable) : FeedbackException(message, cause)
}