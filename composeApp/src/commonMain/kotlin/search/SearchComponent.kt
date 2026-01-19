package search

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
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

    fun onSearchQueryChanged(query: String)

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
    private val searchPreferences: SearchPreferences,
    private val reviewManager: AppReviewManager,
    private val reviewComponent: ReviewComponent,
    private val settingsRepository: SettingsRepository,
    private val onOutput: OnOutput<SearchComponent.Output>
) : ComponentContext by componentContext, SearchComponent {
    override val searchQuery: MutableValue<String> = MutableValue("")
    override val searchResults: MutableValue<SearchResultList> =
        MutableValue(SearchResultList.empty())
    override val filters: MutableValue<FilterList> = MutableValue(FilterList.empty())
    override val isLoading: MutableValue<Boolean> = MutableValue(false)
    override val hasError: MutableValue<Boolean> = MutableValue(false)

    private var searchJob: Job? = null

    override fun onSearchResultClicked(result: SearchResult) {
        componentScope.safeLaunch {
            dictionaryRepository.storeToLatestSearch(result.word)
            // Track word opened from search results
            AnalyticsEvents.trackWordOpenedFromList(analytics, result.word, "search_results")
            onOutput(SearchComponent.Output.OnClickOnSearchResult(result.word))
        }
    }

    override fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        searchJob?.cancel()

        // Block empty search queries - don't execute search or track analytics
        if (query.isBlank()) {
            searchResults.value = SearchResultList.empty()
            hasError.value = false
            isLoading.value = false
            return
        }

        searchJob = componentScope.safeLaunch(
            errorHandler = errorHandler,
            showError = false, // Don't show toast for search errors
            onException = {
                // Handle search errors by showing placeholder
                hasError.value = true
            },
            finally = {
                // Always stop loading regardless of success or error
                isLoading.value = false
            }
        ) {
            isLoading.value = true
            hasError.value = false
            delay(SEARCH_DEBOUNCE)
            search(searchQuery.value).let {
                searchResults.value = it
                hasError.value = false

                // Check if this is the first search before incrementing
                val currentCount = searchPreferences.searchCount
                val isFirstSearch = currentCount == 0

                // Track search event with source and first search flag
                val resultFound = it.list.isNotEmpty()
                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = resultFound,
                    searchSource = "search_bar",
                    isFirstSearch = isFirstSearch
                )

                // Update search count and user property
                val newCount = searchPreferences.incrementSearchCount()
                AnalyticsEvents.setWordsSearchedCount(analytics, newCount)

                // Track second search for habit formation (P3)
                if (newCount == 2) {
                    val firstSearchSource = settingsRepository.getFirstSearchSource() ?: "unknown"
                    val firstSearchTime = settingsRepository.getFirstSearchTime()
                    if (firstSearchTime > 0) {
                        val timeSinceFirst = Clock.System.now().toEpochMilliseconds() - firstSearchTime
                        AnalyticsEvents.trackSecondSearchCompleted(analytics, firstSearchSource, timeSinceFirst)
                    }
                }

                // Record first search info for second search tracking
                if (isFirstSearch && resultFound) {
                    settingsRepository.setFirstSearchTime(Clock.System.now().toEpochMilliseconds())
                    settingsRepository.setFirstSearchSource("search_bar")
                }

                // Track for review prompting
                reviewManager.onWordSearched()
                // Check if we should show review after multiple searches
                reviewComponent.checkForReviewOpportunity("after_search")
            }
        }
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
        searchResults.value = SearchResultList.empty()
        hasError.value = false
    }

    private suspend fun search(query: String) =
        dictionaryRepository.search(query, filters.value.list.filter { it.isActive })

    init {
        componentScope.safeLaunch {
            filters.value = dictionaryRepository.getListOfFilters().toFilterList()
        }
    }

    override fun getScreenName(): String = "search"

    companion object {
        private const val SEARCH_DEBOUNCE = 1000L
    }
}
