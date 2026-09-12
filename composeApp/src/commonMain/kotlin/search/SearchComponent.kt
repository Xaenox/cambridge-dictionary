package search

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import home.HomeComponent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import review.AppReviewManager
import review.ReviewComponent
import search.FilterList.Companion.toFilterList
import settings.SettingsRepository
import utils.AnalyticsScreenProvider
import utils.MediaController
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface SearchComponent : AnalyticsScreenProvider {
    val searchQuery: Value<String>
    val searchResults: Value<SearchResultList>
    val filters: Value<FilterList>
    val isLoading: Value<Boolean>
    val hasError: Value<Boolean>
    val recentSearch: Value<List<String>>

    fun onSearchQueryChanged(query: String)

    fun onSearchCleared()

    fun onFilterClicked(filter: Filter)

    fun onSearchResultClicked(result: SearchResult)

    fun onPronounceClicked(pronounceURI: String)

    fun onRecentSearchClicked(word: String)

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
    private val initialQuery: String = "",
    private val initialSearchSource: String = HomeComponent.SEARCH_SOURCE_SEARCH_BAR,
    private val onOutput: OnOutput<SearchComponent.Output>,
) : ComponentContext by componentContext, SearchComponent {
    override val searchQuery: MutableValue<String> = MutableValue(initialQuery)
    override val searchResults: MutableValue<SearchResultList> =
        MutableValue(SearchResultList.empty())
    override val filters: MutableValue<FilterList> = MutableValue(FilterList.empty())
    override val isLoading: MutableValue<Boolean> = MutableValue(false)
    override val hasError: MutableValue<Boolean> = MutableValue(false)
    override val recentSearch: MutableValue<List<String>> = MutableValue(emptyList())

    private var searchJob: Job? = null

    override fun onSearchResultClicked(result: SearchResult) {
        componentScope.safeLaunch {
            dictionaryRepository.storeToLatestSearch(result.word)
            AnalyticsEvents.trackWordOpenedFromList(analytics, result.word, "search_results")
            onOutput(SearchComponent.Output.OnClickOnSearchResult(result.word))
        }
    }

    override fun onSearchQueryChanged(query: String) =
        runSearch(query, HomeComponent.SEARCH_SOURCE_SEARCH_BAR)

    private fun runSearch(query: String, searchSource: String) {
        searchQuery.value = query
        searchJob?.cancel()

        if (query.isBlank()) {
            searchResults.value = SearchResultList.empty()
            hasError.value = false
            isLoading.value = false
            return
        }

        searchJob = componentScope.safeLaunch(
            errorHandler = errorHandler,
            showError = false,
            onException = {
                hasError.value = true
            },
            finally = {
                isLoading.value = false
            }
        ) {
            isLoading.value = true
            hasError.value = false
            delay(SEARCH_DEBOUNCE)
            search(searchQuery.value).let {
                searchResults.value = it
                hasError.value = false

                val currentCount = searchPreferences.searchCount
                val isFirstSearch = currentCount == 0

                val resultFound = it.list.isNotEmpty()
                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = resultFound,
                    searchSource = searchSource,
                    isFirstSearch = isFirstSearch
                )

                val newCount = searchPreferences.incrementSearchCount()
                AnalyticsEvents.setWordsSearchedCount(analytics, newCount)

                if (newCount == 2) {
                    val firstSearchSource = settingsRepository.getFirstSearchSource() ?: "unknown"
                    val firstSearchTime = settingsRepository.getFirstSearchTime()
                    if (firstSearchTime > 0) {
                        val timeSinceFirst = Clock.System.now().toEpochMilliseconds() - firstSearchTime
                        AnalyticsEvents.trackSecondSearchCompleted(analytics, firstSearchSource, timeSinceFirst)
                    }
                }

                if (isFirstSearch && resultFound) {
                    settingsRepository.setFirstSearchTime(Clock.System.now().toEpochMilliseconds())
                    settingsRepository.setFirstSearchSource(searchSource)
                }

                reviewManager.onWordSearched()
                reviewComponent.checkForReviewOpportunity("after_search")
            }
        }
    }

    override fun onRecentSearchClicked(word: String) {
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "history")
        onOutput(SearchComponent.Output.OnClickOnSearchResult(word))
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
        componentScope.safeLaunch {
            recentSearch.value = dictionaryRepository.getLatestSearch()
        }
        if (initialQuery.isNotBlank()) {
            runSearch(initialQuery, initialSearchSource)
        }
    }

    override fun getScreenName(): String = "search"

    companion object {
        private const val SEARCH_DEBOUNCE = 1000L
    }
}
