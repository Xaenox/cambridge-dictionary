package search

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import kotlinx.datetime.Clock
import review.AppReviewManager
import review.ReviewComponent
import settings.SettingsRepository

/**
 * Sends exactly one `word_searched` per completed search.
 *
 * A search settles when its results (or failure) for a normalized query arrive.
 * Settling alone sends nothing: intermediate input settles too. The settled search
 * is reported once, when the user acts on it (keyboard search, result tap) or ends
 * the session with it on screen (clears the field, leaves the screen). Editing the
 * query discards an unreported settled search, because the new query replaces it.
 */
internal class CompletedSearchReporter(
    private val analytics: AnalyticsTracker,
    private val searchPreferences: SearchPreferences,
    private val settingsRepository: SettingsRepository,
    private val reviewManager: AppReviewManager,
    private val reviewComponent: ReviewComponent,
    private val launchBookkeeping: (suspend () -> Unit) -> Unit,
    private val searchSource: String = SEARCH_SOURCE_SEARCH_BAR,
) {
    private data class SettledSearch(
        val query: String,
        val status: SearchResultStatus,
        val errorType: SearchErrorType?,
        val isReported: Boolean = false,
    )

    private var settled: SettledSearch? = null

    fun onSettled(query: String, status: SearchResultStatus, errorType: SearchErrorType?) {
        settled = SettledSearch(query, status, errorType)
    }

    fun isSettled(query: String): Boolean = settled?.query == query

    fun discard() {
        settled = null
    }

    fun complete(trigger: SearchTrigger) {
        val search = settled ?: return
        if (search.isReported) return
        settled = search.copy(isReported = true)

        val isFirstSearch = searchPreferences.searchCount == 0
        AnalyticsEvents.trackWordSearched(
            analytics = analytics,
            word = search.query,
            resultStatus = search.status,
            trigger = trigger,
            searchSource = searchSource,
            isFirstSearch = isFirstSearch,
            errorType = search.errorType,
        )
        // A failed request is not a search the user got an answer to.
        if (search.status == SearchResultStatus.ERROR) return

        val newCount = searchPreferences.incrementSearchCount()
        AnalyticsEvents.setWordsSearchedCount(analytics, newCount)
        launchBookkeeping {
            recordMilestones(newCount, isFirstSearch, search.status == SearchResultStatus.FOUND)
        }
    }

    private suspend fun recordMilestones(newCount: Int, isFirstSearch: Boolean, isFound: Boolean) {
        if (newCount == SECOND_SEARCH) {
            val firstSearchSource = settingsRepository.getFirstSearchSource() ?: "unknown"
            val firstSearchTime = settingsRepository.getFirstSearchTime()
            if (firstSearchTime > 0) {
                val timeSinceFirst = Clock.System.now().toEpochMilliseconds() - firstSearchTime
                AnalyticsEvents.trackSecondSearchCompleted(analytics, firstSearchSource, timeSinceFirst)
            }
        }
        if (isFirstSearch && isFound) {
            settingsRepository.setFirstSearchTime(Clock.System.now().toEpochMilliseconds())
            settingsRepository.setFirstSearchSource(searchSource)
        }
        reviewManager.onWordSearched()
        reviewComponent.checkForReviewOpportunity("after_search")
    }

    companion object {
        const val SEARCH_SOURCE_SEARCH_BAR = "search_bar"
        private const val SECOND_SEARCH = 2
    }
}
