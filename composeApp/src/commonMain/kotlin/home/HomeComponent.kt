package home

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnPause
import com.arkivanov.essenty.lifecycle.doOnResume
import error.domain.ErrorHandler
import kotlinx.coroutines.Job
import kotlinx.datetime.Clock
import purchases.SubscriptionManager
import utils.AnalyticsScreenProvider
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface HomeComponent : AnalyticsScreenProvider {

    val wordOfTheDay: Value<WordOfTheDay>
    val recentSearch: Value<List<String>>
    val dailyQuiz: Value<DailyQuiz>
    val suggestedWords: Value<List<String>>

    /**
     * Opens the search screen, optionally prefilled with [query].
     * [source] is propagated into analytics for the auto-triggered search
     * (e.g. "search_bar" for a tap on the empty field, "home_paste_clipboard"
     * for the paste-from-clipboard CTA).
     */
    fun openSearch(query: String = "", source: String = SEARCH_SOURCE_SEARCH_BAR)

    fun openRecentSearchWord(word: String)

    fun openWordOfTheDayDetails(word: String)

    fun onSuggestionClicked(word: String, position: Int)

    fun trackSuggestionsShown()

    /**
     * Called when user navigates away via bottom navigation.
     * Prevents false "abandoned" event tracking.
     */
    fun onNavigatingAway()

    sealed class Output {
        data class Search(val query: String = "", val source: String = SEARCH_SOURCE_SEARCH_BAR) : Output()
        data class WordDetails(val word: String, val searchSource: String) : Output()
        data object ShowPaywall : Output()
    }

    companion object {
        const val SEARCH_SOURCE_SEARCH_BAR = "search_bar"
        const val SEARCH_SOURCE_CLIPBOARD = "home_paste_clipboard"
    }
}

class DefaultHomeComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val subscriptionManager: SubscriptionManager,
    private val errorHandler: ErrorHandler,
    private val analytics: AnalyticsTracker,
    private val onOutput: OnOutput<HomeComponent.Output>
) : HomeComponent, ComponentContext by componentContext {

    fun onPremiumFeatureClicked() {
        if (!subscriptionManager.isPremiumUser()) {
            onOutput(HomeComponent.Output.ShowPaywall)
        }
    }

    override val wordOfTheDay: MutableValue<WordOfTheDay> = MutableValue(WordOfTheDay.emptyWord())
    override val recentSearch: MutableValue<List<String>> = MutableValue(emptyList())
    override val dailyQuiz: MutableValue<DailyQuiz> = MutableValue(DailyQuiz.emptyQuiz())
    override val suggestedWords: Value<List<String>> = MutableValue(
        listOf("hello", "beautiful", "serendipity", "wanderlust", "coffee", "music")
    )

    private var recentSearchUpdateJob: Job? = null

    private var screenStartTime: Long = 0L
    private var hadInteraction: Boolean = false

    override fun openSearch(query: String, source: String) {
        hadInteraction = true
        onOutput(HomeComponent.Output.Search(query = query, source = source))
    }

    override fun openRecentSearchWord(word: String) {
        hadInteraction = true
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "history")
        onOutput(HomeComponent.Output.WordDetails(word, searchSource = "history"))
    }

    override fun openWordOfTheDayDetails(word: String) {
        hadInteraction = true
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "word_of_day")
        onOutput(HomeComponent.Output.WordDetails(word, searchSource = "word_of_day"))
    }

    override fun onSuggestionClicked(word: String, position: Int) {
        hadInteraction = true
        AnalyticsEvents.trackHomeSuggestionTapped(analytics, word, position)
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "home_suggestion")
        onOutput(HomeComponent.Output.WordDetails(word, searchSource = "home_suggestion"))
    }

    private var suggestionsShownTracked = false

    override fun trackSuggestionsShown() {
        if (!suggestionsShownTracked) {
            suggestionsShownTracked = true
            AnalyticsEvents.trackHomeSuggestionsShown(analytics, suggestedWords.value.size)
        }
    }

    override fun onNavigatingAway() {
        hadInteraction = true
    }

    override fun getScreenName(): String = "home"

    init {
        lifecycle.doOnCreate {
            componentScope.safeLaunch(errorHandler = errorHandler) {
                wordOfTheDay.value = dictionaryRepository.getWordOfTheDay()
                AnalyticsEvents.trackRandomWordViewed(analytics, wordOfTheDay.value.word)
            }
            componentScope.safeLaunch(errorHandler = errorHandler) {
                dailyQuiz.value = dictionaryRepository.getDailyQuiz()
            }
        }

        lifecycle.doOnResume {
            screenStartTime = Clock.System.now().toEpochMilliseconds()
            hadInteraction = false

            recentSearchUpdateJob?.cancel()
            recentSearchUpdateJob = componentScope.safeLaunch {
                recentSearch.value = dictionaryRepository.getLatestSearch()
            }
        }

        lifecycle.doOnPause {
            if (!hadInteraction && screenStartTime > 0) {
                val sessionDuration = Clock.System.now().toEpochMilliseconds() - screenStartTime
                // suggestionsShownTracked reflects what the user actually saw, not just
                // whether the suggestions state held data — avoids false negatives when
                // recent searches took over before the suggestions composable ran.
                AnalyticsEvents.trackHomeScreenAbandoned(
                    analytics = analytics,
                    sessionDurationMs = sessionDuration,
                    suggestionsVisible = suggestionsShownTracked,
                    anyInteraction = false
                )
            }
        }
    }
}
