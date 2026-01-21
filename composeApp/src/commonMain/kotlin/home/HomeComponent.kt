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

    fun openSearch()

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
        data object Search : Output()
        data class WordDetails(val word: String, val searchSource: String) : Output()
        data object ShowPaywall : Output()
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
        // else handle premium feature
    }
    override val wordOfTheDay: MutableValue<WordOfTheDay> = MutableValue(WordOfTheDay.emptyWord())
    override val recentSearch: MutableValue<List<String>> = MutableValue(emptyList())
    override val dailyQuiz: MutableValue<DailyQuiz> = MutableValue(DailyQuiz.emptyQuiz())
    override val suggestedWords: Value<List<String>> = MutableValue(
        listOf("hello", "beautiful", "serendipity", "wanderlust", "coffee", "music")
    )

    private var recentSearchUpdateJob: Job? = null

    // Tracking for home_screen_abandoned event
    private var screenStartTime: Long = 0L
    private var hadInteraction: Boolean = false

    override fun openSearch() {
        hadInteraction = true
        onOutput(HomeComponent.Output.Search)
    }

    override fun openRecentSearchWord(word: String) {
        hadInteraction = true
        // Track word opened from history list
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "history")
        onOutput(HomeComponent.Output.WordDetails(word, searchSource = "history"))
    }

    override fun openWordOfTheDayDetails(word: String) {
        hadInteraction = true
        // Track word opened from word of the day
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "word_of_day")
        onOutput(HomeComponent.Output.WordDetails(word, searchSource = "word_of_day"))
    }

    override fun onSuggestionClicked(word: String, position: Int) {
        hadInteraction = true
        // Track home suggestion tapped (with position details)
        AnalyticsEvents.trackHomeSuggestionTapped(analytics, word, position)
        // Track word opened from list (for consistency with other sources)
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
                // Track random word viewed event
                AnalyticsEvents.trackRandomWordViewed(analytics, wordOfTheDay.value.word)
                dailyQuiz.value = dictionaryRepository.getDailyQuiz()
            }
        }

        lifecycle.doOnResume {
            // Reset tracking state on resume
            screenStartTime = Clock.System.now().toEpochMilliseconds()
            hadInteraction = false

            recentSearchUpdateJob?.cancel()
            recentSearchUpdateJob = componentScope.safeLaunch {
                recentSearch.value = dictionaryRepository.getLatestSearch()
            }
        }

        lifecycle.doOnPause {
            // Track home screen abandoned if user didn't interact
            if (!hadInteraction && screenStartTime > 0) {
                val sessionDuration = Clock.System.now().toEpochMilliseconds() - screenStartTime
                // Use suggestionsShownTracked as more accurate indicator of UI state
                val suggestionsVisible = suggestionsShownTracked
                AnalyticsEvents.trackHomeScreenAbandoned(
                    analytics = analytics,
                    sessionDurationMs = sessionDuration,
                    suggestionsVisible = suggestionsVisible,
                    anyInteraction = false
                )
            }
        }
    }

}
