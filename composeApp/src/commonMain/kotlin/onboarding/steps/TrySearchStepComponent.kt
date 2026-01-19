package onboarding.steps

import DictionaryRepository
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import error.domain.ErrorHandler
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import word.WordDetails

interface TrySearchStepComponent {
    val searchQuery: Value<String>
    val searchState: Value<SearchState>
    val suggestedWords: Value<List<String>>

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
        data class SearchCompleted(val word: String, val method: String) : Output()
        data object SkipClicked : Output()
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

    private val _suggestedWords = MutableValue(
        listOf("hello", "serendipity", "ubiquitous")
    )
    override val suggestedWords: Value<List<String>> = _suggestedWords

    private var hasCompletedSearch = false
    private var searchMethod = "typed"

    override fun onSearchQueryChanged(query: String) {
        _searchQuery.update { query }
    }

    override fun onSearchSubmit() {
        val query = _searchQuery.value.trim()
        if (query.isBlank()) return

        searchMethod = "typed"
        performSearch(query)
    }

    override fun onSuggestionClicked(word: String) {
        _searchQuery.update { word }
        searchMethod = "suggestion_tap"
        performSearch(word)
    }

    override fun onSkipClicked() {
        onOutput(TrySearchStepComponent.Output.SkipClicked)
    }

    override fun onContinueClicked() {
        if (hasCompletedSearch) {
            onOutput(TrySearchStepComponent.Output.ContinueClicked)
        }
    }

    private fun performSearch(query: String) {
        _searchState.update { TrySearchStepComponent.SearchState.Loading }

        componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            try {
                val wordDetails = dictionaryRepository.getWordDetails(query)
                _searchState.update { TrySearchStepComponent.SearchState.Success(wordDetails) }
                hasCompletedSearch = true

                // Report search completed
                onOutput(TrySearchStepComponent.Output.SearchCompleted(query, searchMethod))
            } catch (e: Exception) {
                _searchState.update {
                    TrySearchStepComponent.SearchState.Error("Word not found. Try another one!")
                }
            }
        }
    }
}
