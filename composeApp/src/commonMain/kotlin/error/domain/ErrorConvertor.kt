package error.domain


open class ErrorConvertor {
    suspend fun convert(t: Throwable): ApplicationError {
        return when (t) {
            is ApplicationError -> t
            else -> ApplicationError("Default error", t.cause)
        }
    }
}