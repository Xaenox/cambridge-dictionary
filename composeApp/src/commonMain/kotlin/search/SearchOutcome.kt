package search

import error.domain.HttpStatusError
import utils.ErrorException

/** `result_status` of `word_searched`: an error is never reported as `not_found`. */
enum class SearchResultStatus(val analyticsValue: String) {
    FOUND("found"),
    NOT_FOUND("not_found"),
    ERROR("error"),
}

/** `error_type` of `word_searched` when `result_status = error`. */
enum class SearchErrorType(val analyticsValue: String) {
    NETWORK("network"),
    SERVER("server"),
    UNKNOWN("unknown"),
}

/** `trigger` of `word_searched`: the user action that completed the search. */
enum class SearchTrigger(val analyticsValue: String) {
    TYPING_PAUSE("typing_pause"),
    SUBMIT("submit"),
    RESULT_TAP("result_tap"),
    SUGGESTION_TAP("suggestion_tap"),
    HISTORY("history"),

    /** "Try again" tapped: completes the failed attempt the user retried. */
    RETRY("retry"),
}

/** Why a dictionary lookup produced no entry. */
sealed interface LookupFailure {
    val resultStatus: SearchResultStatus
    val errorType: SearchErrorType?

    data object NotFound : LookupFailure {
        override val resultStatus = SearchResultStatus.NOT_FOUND
        override val errorType: SearchErrorType? = null
    }

    data class Error(override val errorType: SearchErrorType) : LookupFailure {
        override val resultStatus = SearchResultStatus.ERROR
    }
}

/** Queries are trimmed and lowercased before searching, caching and analytics. */
fun normalizeSearchQuery(raw: String): String = raw.trim().lowercase()

/**
 * HTTP 404 means the word does not exist. Any other HTTP status (today the API
 * also answers 500 for unknown words) and any transport failure is an error.
 */
fun Throwable.toLookupFailure(): LookupFailure {
    val status = when (this) {
        is HttpStatusError -> status
        is ErrorException -> httpStatus
        else -> null
    }
    return when {
        status == HTTP_NOT_FOUND -> LookupFailure.NotFound
        status != null -> LookupFailure.Error(SearchErrorType.SERVER)
        isTransportFailure() -> LookupFailure.Error(SearchErrorType.NETWORK)
        else -> LookupFailure.Error(SearchErrorType.UNKNOWN)
    }
}

private const val HTTP_NOT_FOUND = 404

private val TRANSPORT_FAILURE_NAMES = listOf(
    "UnknownHost",
    "UnresolvedAddress",
    "Connect",
    "SocketTimeout",
    "Socket",
    "NoRouteToHost",
    "Timeout",
    "SSL",
    "IOException",
)

private fun Throwable.isTransportFailure(): Boolean =
    generateSequence(this) { it.cause }
        .take(MAX_CAUSE_DEPTH)
        .any { error ->
            val name = error::class.simpleName.orEmpty()
            TRANSPORT_FAILURE_NAMES.any { name.contains(it) }
        }

private const val MAX_CAUSE_DEPTH = 5
