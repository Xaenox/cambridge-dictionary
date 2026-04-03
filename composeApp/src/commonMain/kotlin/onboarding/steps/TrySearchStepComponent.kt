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
import error.domain.isDnsError
import error.domain.isNetworkError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.Clock
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import word.WordDetails
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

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
    fun retrySearch()

    enum class SearchErrorType {
        NOT_FOUND,
        NETWORK,
        TIMEOUT,
        SERVER,
        CANCELLED,
        UNKNOWN;

        val analyticsName: String get() = name.lowercase()
    }

    sealed class SearchState {
        data object Idle : SearchState()
        data object Loading : SearchState()
        data class SlowSearch(val query: String) : SearchState()
        data class Success(val wordDetails: WordDetails) : SearchState()
        data class Error(val errorType: SearchErrorType, val query: String) : SearchState()
    }

    sealed class Output {
        data class SearchCompleted(
            val word: String,
            val method: String,
            val suggestionPosition: Int? = null,
            val timeOnStepMs: Long = 0L,
            val entryId: String = ""
        ) : Output()
        data class SkipClicked(
            val timeOnStepMs: Long = 0L,
            val entryId: String = ""
        ) : Output()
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

    companion object {
        private const val SEARCH_TIMEOUT_MS = 20_000L
        private const val SLOW_SEARCH_THRESHOLD_MS = 3_000L
    }

    @OptIn(ExperimentalUuidApi::class)
    private val entryId: String = Uuid.random().toString()

    @OptIn(ExperimentalUuidApi::class)
    private var currentAttemptId: String = Uuid.random().toString()

    private var retryCount = 0
    private var currentSearchJob: Job? = null
    private var lastQuery: String = ""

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
        retryCount = 0
        performSearch(query)
    }

    override fun onSuggestionClicked(word: String) {
        _searchQuery.update { word }
        searchMethod = "suggestion_tap"
        suggestionPosition = _suggestedWords.value.indexOf(word).takeIf { it >= 0 }
        retryCount = 0
        performSearch(word)
    }

    override fun onSkipClicked() {
        val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
        onOutput(TrySearchStepComponent.Output.SkipClicked(timeOnStep, entryId))
    }

    override fun onContinueClicked() {
        if (hasCompletedSearch) {
            val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
            onOutput(TrySearchStepComponent.Output.SearchCompleted(
                word = lastQuery,
                method = searchMethod,
                suggestionPosition = suggestionPosition,
                timeOnStepMs = timeOnStep,
                entryId = entryId
            ))
        }
    }

    override fun retrySearch() {
        val query = lastQuery
        if (query.isBlank()) return
        retryCount++
        performSearch(query)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun performSearch(query: String) {
        // Cancel any in-flight search
        currentSearchJob?.cancel()

        currentAttemptId = Uuid.random().toString()
        lastQuery = query
        _searchState.update { TrySearchStepComponent.SearchState.Loading }

        val attemptId = currentAttemptId
        val searchStartTime = Clock.System.now().toEpochMilliseconds()

        // Track request started
        AnalyticsEvents.trackOnboardingTrySearchRequestStarted(
            analytics = analytics,
            attemptId = attemptId,
            entryId = entryId,
            queryLength = query.length,
            method = searchMethod,
            retryCount = retryCount
        )

        // Launch slow-search indicator after threshold
        val slowSearchJob = componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            delay(SLOW_SEARCH_THRESHOLD_MS)
            // Only show if still loading (not cancelled/completed)
            val currentState = _searchState.value
            if (currentState is TrySearchStepComponent.SearchState.Loading) {
                _searchState.update { TrySearchStepComponent.SearchState.SlowSearch(query) }
            }
        }

        currentSearchJob = componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            try {
                val result = withTimeoutOrNull(SEARCH_TIMEOUT_MS) {
                    dictionaryRepository.getWordDetails(query)
                }

                slowSearchJob.cancel()
                val latencyMs = Clock.System.now().toEpochMilliseconds() - searchStartTime

                if (result != null) {
                    _searchState.update { TrySearchStepComponent.SearchState.Success(result) }
                    hasCompletedSearch = true

                    AnalyticsEvents.trackOnboardingTrySearchCtaEnabled(
                        analytics = analytics,
                        attemptId = attemptId,
                        entryId = entryId
                    )

                    AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                        analytics = analytics,
                        attemptId = attemptId,
                        entryId = entryId,
                        success = true,
                        latencyMs = latencyMs,
                        errorType = null,
                        retryCount = retryCount
                    )

                    AnalyticsEvents.trackWordSearched(
                        analytics = analytics,
                        word = query,
                        resultFound = true,
                        searchSource = "onboarding_try_search"
                    )
                } else {
                    // withTimeoutOrNull returned null => timeout
                    val errorType = TrySearchStepComponent.SearchErrorType.TIMEOUT
                    _searchState.update {
                        TrySearchStepComponent.SearchState.Error(errorType, query)
                    }

                    AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                        analytics = analytics,
                        attemptId = attemptId,
                        entryId = entryId,
                        success = false,
                        latencyMs = latencyMs,
                        errorType = errorType.analyticsName,
                        retryCount = retryCount
                    )

                    AnalyticsEvents.trackOnboardingTrySearchErrorShown(
                        analytics = analytics,
                        attemptId = attemptId,
                        entryId = entryId,
                        errorType = errorType.analyticsName
                    )
                }
            } catch (e: CancellationException) {
                slowSearchJob.cancel()
                // Don't track anything — coroutine was cancelled (user navigated away or started new search)
                throw e
            } catch (e: Exception) {
                slowSearchJob.cancel()
                val latencyMs = Clock.System.now().toEpochMilliseconds() - searchStartTime
                val errorType = classifyError(e)

                _searchState.update {
                    TrySearchStepComponent.SearchState.Error(errorType, query)
                }

                AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                    analytics = analytics,
                    attemptId = attemptId,
                    entryId = entryId,
                    success = false,
                    latencyMs = latencyMs,
                    errorType = errorType.analyticsName,
                    retryCount = retryCount
                )

                AnalyticsEvents.trackOnboardingTrySearchErrorShown(
                    analytics = analytics,
                    attemptId = attemptId,
                    entryId = entryId,
                    errorType = errorType.analyticsName
                )

                // Only track word_searched for not_found (real search result), not for infra errors
                if (errorType == TrySearchStepComponent.SearchErrorType.NOT_FOUND) {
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

    private fun classifyError(e: Exception): TrySearchStepComponent.SearchErrorType {
        return when {
            e is error.domain.DnsResolutionError || e is error.domain.NoInternetError ->
                TrySearchStepComponent.SearchErrorType.NETWORK
            e is error.domain.NetworkError || e.isNetworkError() || e.isDnsError() ->
                TrySearchStepComponent.SearchErrorType.NETWORK
            e is error.domain.ApiError ->
                TrySearchStepComponent.SearchErrorType.SERVER
            else -> TrySearchStepComponent.SearchErrorType.NOT_FOUND
        }
    }

    // Note: SearchErrorType.CANCELLED is never returned by classifyError —
    // CancellationException is caught and re-thrown before reaching error classification.
    // SearchErrorType.UNKNOWN is reserved for future use if we need to distinguish
    // unexpected errors from genuine "not found" responses.
}
