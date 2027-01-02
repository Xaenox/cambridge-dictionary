package onboarding.steps

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.decompose.value.update
import error.domain.ErrorHandler
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.datetime.Clock
import search.SearchErrorType
import search.SearchResultStatus
import search.SearchTrigger
import search.normalizeSearchQuery
import search.toLookupFailure
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import word.WordDetails

interface TrySearchStepComponent {
    val searchQuery: Value<String>
    val searchState: Value<SearchState>
    val suggestedWords: Value<List<String>>
    val canContinue: Value<Boolean>

    fun onSearchQueryChanged(query: String)
    fun onSearchSubmit()
    fun onSuggestionClicked(word: String)

    /** Repeats the last lookup after a network or server error. */
    fun onRetryClicked()
    fun onSkipClicked()
    fun onContinueClicked()

    sealed class SearchState {
        data object Idle : SearchState()
        data object Loading : SearchState()
        data class Success(val wordDetails: WordDetails) : SearchState()
        /** [errorType]: network or server failure; null when the word was not found. */
        data class Error(val message: String, val errorType: SearchErrorType? = null) : SearchState()
    }

    sealed class Output {
        data class SearchCompleted(
            val word: String,
            val method: String,
            val suggestionPosition: Int? = null,
            val timeOnStepMs: Long = 0L
        ) : Output()
        data class SkipClicked(val timeOnStepMs: Long = 0L) : Output()
        data object ContinueClicked : Output()
    }
}

class DefaultTrySearchStepComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<TrySearchStepComponent.Output>
) : TrySearchStepComponent, ComponentContext by componentContext {

    private val _searchQuery = MutableValue("")
    override val searchQuery: Value<String> = _searchQuery

    private val _searchState = MutableValue<TrySearchStepComponent.SearchState>(
        TrySearchStepComponent.SearchState.Idle
    )
    override val searchState: Value<TrySearchStepComponent.SearchState> = _searchState

    override val canContinue: Value<Boolean> = _searchState.map { it is TrySearchStepComponent.SearchState.Success }

    private val _suggestedWords = MutableValue(
        listOf("hello", "serendipity", "ubiquitous")
    )
    override val suggestedWords: Value<List<String>> = _suggestedWords

    private var hasCompletedSearch = false
    private var searchMethod = "typed"
    private var suggestionPosition: Int? = null
    private val stepStartTime = Clock.System.now().toEpochMilliseconds()

    override fun onSearchQueryChanged(query: String) {
        _searchQuery.update { query }
    }

    override fun onSearchSubmit() {
        val query = _searchQuery.value.trim()
        if (query.isBlank()) return

        searchMethod = "typed"
        suggestionPosition = null
        performSearch(query, SearchTrigger.SUBMIT)
    }

    override fun onSuggestionClicked(word: String) {
        _searchQuery.update { word }
        searchMethod = "suggestion_tap"
        suggestionPosition = _suggestedWords.value.indexOf(word).takeIf { it >= 0 }
        performSearch(word, SearchTrigger.SUGGESTION_TAP)
    }

    override fun onRetryClicked() {
        val query = lastQuery ?: return
        // A retry is an explicit new search, reported like the search screen does.
        performSearch(query, SearchTrigger.SUBMIT)
    }

    override fun onSkipClicked() {
        val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
        onOutput(TrySearchStepComponent.Output.SkipClicked(timeOnStep))
    }

    override fun onContinueClicked() {
        if (hasCompletedSearch) {
            // Report search completed when user clicks Continue (after seeing the result)
            val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
            onOutput(TrySearchStepComponent.Output.SearchCompleted(
                word = lastSearchedWord,
                method = searchMethod,
                suggestionPosition = suggestionPosition,
                timeOnStepMs = timeOnStep
            ))
        }
    }

    private var lastSearchedWord: String = ""
    private var lastQuery: String? = null

    private fun performSearch(rawQuery: String, trigger: SearchTrigger) {
        val query = normalizeSearchQuery(rawQuery)
        if (query.isEmpty()) return
        lastQuery = query
        _searchState.update { TrySearchStepComponent.SearchState.Loading }

        componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            try {
                val wordDetails = dictionaryRepository.getWordDetails(query)
                _searchState.update { TrySearchStepComponent.SearchState.Success(wordDetails) }
                hasCompletedSearch = true
                lastSearchedWord = query
                trackSearch(query, SearchResultStatus.FOUND, trigger, errorType = null)
                rememberSearchedWord(query)
                // Don't auto-advance - wait for user to click Continue after seeing the result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorHandler.handle(e, TAG, showError = false)
                val failure = e.toLookupFailure()
                _searchState.update {
                    TrySearchStepComponent.SearchState.Error(
                        message = NOT_FOUND_MESSAGE,
                        errorType = failure.errorType,
                    )
                }
                trackSearch(query, failure.resultStatus, trigger, failure.errorType)
            }
        }
    }

    /** Adds a found word to Recent. A storage failure must not turn into a failed search. */
    private suspend fun rememberSearchedWord(word: String) {
        try {
            dictionaryRepository.storeToLatestSearch(word)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorHandler.handle(e, TAG, showError = false)
        }
    }

    private fun trackSearch(
        query: String,
        status: SearchResultStatus,
        trigger: SearchTrigger,
        errorType: SearchErrorType?,
    ) = AnalyticsEvents.trackWordSearched(
        analytics = analytics,
        word = query,
        resultStatus = status,
        trigger = trigger,
        searchSource = SEARCH_SOURCE_ONBOARDING,
        errorType = errorType,
    )

    private companion object {
        const val TAG = "TrySearchStepComponent"
        const val SEARCH_SOURCE_ONBOARDING = "onboarding_try_search"
        const val NOT_FOUND_MESSAGE = "Word not found. Try another one!"
    }
}
