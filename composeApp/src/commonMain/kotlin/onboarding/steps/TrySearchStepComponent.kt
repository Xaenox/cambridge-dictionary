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
import kotlinx.datetime.Clock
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
    fun onSkipClicked()
    fun onContinueClicked()

    sealed class SearchState {
        data object Idle : SearchState()
        data object Loading : SearchState()
        data class Success(val wordDetails: WordDetails) : SearchState()
        data class Error(val message: String) : SearchState()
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
        performSearch(query)
    }

    override fun onSuggestionClicked(word: String) {
        _searchQuery.update { word }
        searchMethod = "suggestion_tap"
        suggestionPosition = _suggestedWords.value.indexOf(word).takeIf { it >= 0 }
        performSearch(word)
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

    private fun performSearch(query: String) {
        _searchState.update { TrySearchStepComponent.SearchState.Loading }

        componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            try {
                val wordDetails = dictionaryRepository.getWordDetails(query)
                _searchState.update { TrySearchStepComponent.SearchState.Success(wordDetails) }
                hasCompletedSearch = true
                lastSearchedWord = query
                // Track successful search - user sees the result now
                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = true,
                    searchSource = "onboarding_try_search"
                )
                // Don't auto-advance - wait for user to click Continue after seeing the result
            } catch (e: Exception) {
                _searchState.update {
                    TrySearchStepComponent.SearchState.Error("Word not found. Try another one!")
                }
                // Track failed search attempt
                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = false,
                    searchSource = "onboarding_try_search"
                )
            }
        }
    }
}
