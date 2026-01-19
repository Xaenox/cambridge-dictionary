package home

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import error.domain.ErrorHandler
import kotlinx.coroutines.Job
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

    sealed class Output {
        data object Search : Output()
        data class WordDetails(val word: String) : Output()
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

    override fun openSearch() {
        onOutput(HomeComponent.Output.Search)
    }

    override fun openRecentSearchWord(word: String) {
        // Track word opened from history list
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "history")
        onOutput(HomeComponent.Output.WordDetails(word))
    }

    override fun openWordOfTheDayDetails(word: String) {
        // Track word opened from word of the day
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "word_of_day")
        onOutput(HomeComponent.Output.WordDetails(word))
    }

    override fun onSuggestionClicked(word: String, position: Int) {
        // Track home suggestion tapped
        AnalyticsEvents.trackHomeSuggestionTapped(analytics, word, position)
        onOutput(HomeComponent.Output.WordDetails(word))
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
            recentSearchUpdateJob?.cancel()
            recentSearchUpdateJob = componentScope.safeLaunch {
                recentSearch.value = dictionaryRepository.getLatestSearch()
            }
        }
    }

}
