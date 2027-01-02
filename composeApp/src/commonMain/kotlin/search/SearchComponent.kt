package search

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnStop
import error.domain.ErrorHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import search.FilterList.Companion.toFilterList
import utils.AnalyticsScreenProvider
import utils.MediaController
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import review.AppReviewManager
import review.ReviewComponent
import settings.SettingsRepository

interface SearchComponent : AnalyticsScreenProvider {
    val searchQuery: Value<String>
    val searchResults: Value<SearchResultList>
    val filters: Value<FilterList>
    val isLoading: Value<Boolean>
    val hasError: Value<Boolean>

    /** Why the search failed: network (offline) or server. Only meaningful while [hasError] is true. */
    val errorType: Value<SearchErrorType>

    fun onSearchQueryChanged(query: String)

    /** Keyboard search action: searches at once, skipping the typing debounce. */
    fun onSearchSubmitted()

    fun onRetryClicked()

    fun onSearchCleared()

    fun onFilterClicked(filter: Filter)

    fun onSearchResultClicked(result: SearchResult)

    fun onPronounceClicked(pronounceURI: String)

    fun onBackButtonClicked()

    sealed interface Output {
        data class OnClickOnSearchResult(val word: String) : Output

        data object OnBackButtonClicked : Output
    }
}

class DefaultSearchComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val mediaController: MediaController,
    private val errorHandler: ErrorHandler,
    private val analytics: AnalyticsTracker,
    searchPreferences: SearchPreferences,
    reviewManager: AppReviewManager,
    reviewComponent: ReviewComponent,
    settingsRepository: SettingsRepository,
    private val onOutput: OnOutput<SearchComponent.Output>
) : ComponentContext by componentContext, SearchComponent {
    override val searchQuery: MutableValue<String> = MutableValue("")
    override val searchResults: MutableValue<SearchResultList> =
        MutableValue(SearchResultList.empty())
    override val filters: MutableValue<FilterList> = MutableValue(FilterList.empty())
    override val isLoading: MutableValue<Boolean> = MutableValue(false)
    override val hasError: MutableValue<Boolean> = MutableValue(false)
    override val errorType: MutableValue<SearchErrorType> = MutableValue(SearchErrorType.UNKNOWN)

    private var searchJob: Job? = null
    private var searchGeneration = 0
    private var activeQuery: String? = null
    private var isSubmitPending = false

    private val completedSearches = CompletedSearchReporter(
        analytics = analytics,
        searchPreferences = searchPreferences,
        settingsRepository = settingsRepository,
        reviewManager = reviewManager,
        reviewComponent = reviewComponent,
        launchBookkeeping = { block ->
            componentScope.safeLaunch(errorHandler = errorHandler, showError = false) { block() }
        },
    )

    override fun onSearchResultClicked(result: SearchResult) {
        completedSearches.complete(SearchTrigger.RESULT_TAP)
        AnalyticsEvents.trackWordOpenedFromList(analytics, result.word, "search_results")
        onOutput(SearchComponent.Output.OnClickOnSearchResult(result.word))
    }

    override fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        val normalizedQuery = normalizeSearchQuery(query)
        // Case or surrounding spaces changed only: keep the current search.
        if (normalizedQuery == activeQuery) return

        if (normalizedQuery.isEmpty()) {
            endSearchSession()
            return
        }
        isSubmitPending = false
        completedSearches.discard()
        startSearch(normalizedQuery, debounce = true)
    }

    override fun onSearchSubmitted() {
        val query = normalizeSearchQuery(searchQuery.value)
        if (query.isEmpty()) return
        if (completedSearches.isSettled(query) && searchJob?.isActive != true) {
            completedSearches.complete(SearchTrigger.SUBMIT)
        } else {
            isSubmitPending = true
            startSearch(query, debounce = false)
        }
    }

    override fun onRetryClicked() {
        val query = normalizeSearchQuery(searchQuery.value)
        if (query.isEmpty()) return
        // The failed attempt on screen was seen and acted on: report it before replacing it.
        completedSearches.complete(SearchTrigger.RETRY)
        completedSearches.discard()
        // The retry is an explicit new search, reported as `submit` once it settles.
        isSubmitPending = true
        startSearch(query, debounce = false)
    }

    override fun onBackButtonClicked() {
        onOutput(SearchComponent.Output.OnBackButtonClicked)
    }

    override fun onFilterClicked(filter: Filter) {
        filters.value = filters.value.list.map {
            if (it == filter)
                filter.copy(isActive = !it.isActive)
            else
                it
        }.toFilterList()
    }

    override fun onPronounceClicked(pronounceURI: String) {
        componentScope.safeLaunch {
            mediaController.stopSound()
            mediaController.playSound(pronounceURI)
        }
    }

    override fun onSearchCleared() {
        searchQuery.value = ""
        endSearchSession()
    }

    /** The field became empty: report what the user last saw, then reset. */
    private fun endSearchSession() {
        completedSearches.complete(SearchTrigger.TYPING_PAUSE)
        completedSearches.discard()
        searchJob?.cancel()
        searchGeneration++
        activeQuery = null
        isSubmitPending = false
        searchResults.value = SearchResultList.empty()
        hasError.value = false
        errorType.value = SearchErrorType.UNKNOWN
        isLoading.value = false
    }

    private fun startSearch(query: String, debounce: Boolean) {
        searchJob?.cancel()
        val generation = ++searchGeneration
        activeQuery = query
        isLoading.value = true
        hasError.value = false
        errorType.value = SearchErrorType.UNKNOWN

        searchJob = componentScope.safeLaunch(
            errorHandler = errorHandler,
            showError = false, // The screen shows its own error state
            onException = { error ->
                if (generation == searchGeneration) onSearchFailed(query, error)
            },
            finally = {
                if (generation == searchGeneration) isLoading.value = false
            }
        ) {
            if (debounce) delay(SEARCH_DEBOUNCE)
            val results = search(query)
            if (generation != searchGeneration) return@safeLaunch
            searchResults.value = results
            val status = if (results.list.isEmpty()) {
                SearchResultStatus.NOT_FOUND
            } else {
                SearchResultStatus.FOUND
            }
            onSearchSettled(query, status, errorType = null)
        }
    }

    private fun onSearchFailed(query: String, error: Exception) {
        val failure = error.toLookupFailure()
        searchResults.value = SearchResultList.empty()
        hasError.value = failure is LookupFailure.Error
        errorType.value = failure.errorType ?: SearchErrorType.UNKNOWN
        onSearchSettled(query, failure.resultStatus, failure.errorType)
    }

    private fun onSearchSettled(query: String, status: SearchResultStatus, errorType: SearchErrorType?) {
        completedSearches.onSettled(query, status, errorType)
        if (isSubmitPending) {
            isSubmitPending = false
            completedSearches.complete(SearchTrigger.SUBMIT)
        }
    }

    private suspend fun search(query: String) =
        dictionaryRepository.search(query, filters.value.list.filter { it.isActive })

    init {
        componentScope.safeLaunch {
            filters.value = dictionaryRepository.getListOfFilters().toFilterList()
        }
        // Leaving the screen (back, app in background) completes the search on screen.
        lifecycle.doOnStop { completedSearches.complete(SearchTrigger.TYPING_PAUSE) }
    }

    override fun getScreenName(): String = "search"

    companion object {
        private const val SEARCH_DEBOUNCE = 1000L
    }
}
