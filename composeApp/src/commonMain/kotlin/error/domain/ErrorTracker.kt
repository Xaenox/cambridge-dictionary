package error.domain

interface ErrorTracker {
    fun trackError(tag: String?, error: Throwable)
}