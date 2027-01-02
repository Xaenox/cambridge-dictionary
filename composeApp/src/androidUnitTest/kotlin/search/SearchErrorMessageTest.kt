package search

import localization.AppStrings
import kotlin.test.Test
import kotlin.test.assertSame

class SearchErrorMessageTest {
    @Test
    fun shouldAskToCheckTheConnectionOnlyWhenOffline() {
        assertSame(AppStrings.search.errorConnection, SearchErrorType.NETWORK.toErrorMessage())
        assertSame(AppStrings.search.errorServer, SearchErrorType.SERVER.toErrorMessage())
        assertSame(AppStrings.search.errorServer, SearchErrorType.UNKNOWN.toErrorMessage())
    }
}
