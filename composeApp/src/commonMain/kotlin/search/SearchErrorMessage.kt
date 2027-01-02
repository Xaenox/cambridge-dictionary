package search

import localization.AppStrings
import localization.StringDesc

/**
 * Message for a failed search. Only a network failure asks the user to check the
 * connection; HTTP 5xx and unreadable answers are the dictionary service's fault.
 */
fun SearchErrorType?.toErrorMessage(): StringDesc = when (this) {
    SearchErrorType.NETWORK -> AppStrings.search.errorConnection
    SearchErrorType.SERVER, SearchErrorType.UNKNOWN, null -> AppStrings.search.errorServer
}
