package word

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import home.HomeComponent
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import purchases.SubscriptionManager
import utils.AnalyticsScreenProvider
import utils.MediaController
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import review.AppReviewManager
import search.SearchErrorType
import search.SearchResultStatus
import search.SearchTrigger
import search.normalizeSearchQuery
import search.toLookupFailure
import review.ReviewComponent
import settings.SettingsRepository

interface WordDetailsComponent : AnalyticsScreenProvider {

    val wordDetails: Value<WordDetails>
    val isLoading: Value<Boolean>
    val isPronunciationLoading: Value<Boolean>
    val isFavoriteLoading: Value<Boolean>
    val showFirstSearchCelebration: Value<Boolean>

    fun openSearch()

    fun onPronounceClicked()

    fun onBackPressed()

    fun onRelatedWordClicked(word: String)

    fun onAddToFavoriteClicked()

    fun onRemoveFromFavoriteClicked()

    fun dismissFirstSearchCelebration()

    sealed interface Output {
        data class OnWordClicked(val word: String) : Output

        data object OnSearchClicked : Output

        data object OnBackPressed : Output

        data object ShowPaywall : Output
    }

}

class DefaultWordDetailsComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val word: String,
    private val fromLocal: Boolean,
    private val searchSource: String,
    private val mediaController: MediaController,
    private val subscriptionManager: SubscriptionManager,
    private val errorHandler: ErrorHandler,
    private val analytics: AnalyticsTracker,
    private val reviewManager: AppReviewManager,
    private val reviewComponent: ReviewComponent,
    private val settingsRepository: SettingsRepository,
    private val onOutput: OnOutput<WordDetailsComponent.Output>
) : ComponentContext by componentContext, WordDetailsComponent {

    fun onPremiumFeatureClicked() {
        if (!subscriptionManager.isPremiumUser()) {
            onOutput(WordDetailsComponent.Output.ShowPaywall)
        }
    }

    override val wordDetails: MutableValue<WordDetails> = MutableValue(WordDetails.base(word))
    override val isLoading: MutableValue<Boolean> = MutableValue(true)
    override val isPronunciationLoading: MutableValue<Boolean> = MutableValue(false)
    override val isFavoriteLoading: MutableValue<Boolean> = MutableValue(false)
    override val showFirstSearchCelebration: MutableValue<Boolean> = MutableValue(false)
    override fun openSearch() {
        onOutput(WordDetailsComponent.Output.OnSearchClicked)
    }

    override fun onRelatedWordClicked(word: String) {
        // Track word opened from related word
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "related_word")
        onOutput(WordDetailsComponent.Output.OnWordClicked(word))
    }

    override fun onBackPressed() {
        onOutput(WordDetailsComponent.Output.OnBackPressed)
    }

    override fun onPronounceClicked() {
        if (isPronunciationLoading.value) return

        componentScope.safeLaunch(Dispatchers.IO) {
            try {
                isPronunciationLoading.value = true
                mediaController.stopSound()
                mediaController.playSound(wordDetails.value.pronounceURI)
                // Track pronunciation played event
                AnalyticsEvents.trackPronunciationPlayed(analytics, word)
            } catch (e: Exception) {
                Napier.e { "Error playing pronunciation: ${e.message}" }
            } finally {
                isPronunciationLoading.value = false
            }
        }
    }

    override fun onAddToFavoriteClicked() {
        componentScope.safeLaunch {
            isFavoriteLoading.value = true
            try {
                dictionaryRepository.addToFavorite(
                    word,
                    wordDetails.value.type,
                    wordDetails.value.pronounceURI
                )
                // Update local state immediately
                wordDetails.value = wordDetails.value.copy(isFavorites = true)

                // Track favorite added event
                AnalyticsEvents.trackFavoriteAdded(analytics, word)
                // Update has_favorites user property
                AnalyticsEvents.setHasFavorites(analytics, true)
                // Track for review prompting
                reviewManager.onWordAddedToFavorites()
                // Check if we should show review prompt after adding to favorites
                reviewComponent.checkForReviewOpportunity("word_favorited")
            } finally {
                isFavoriteLoading.value = false
            }
        }
    }

    override fun onRemoveFromFavoriteClicked() {
        componentScope.safeLaunch {
            isFavoriteLoading.value = true
            try {
                dictionaryRepository.removeFromFavorite(word)
                // Update local state immediately
                wordDetails.value = wordDetails.value.copy(isFavorites = false)

                // Track favorite removed event
                AnalyticsEvents.trackFavoriteRemoved(analytics, word)
                // Check if there are any favorites left and update user property
                val hasFavorites = dictionaryRepository.getFavorites().isNotEmpty()
                AnalyticsEvents.setHasFavorites(analytics, hasFavorites)
            } finally {
                isFavoriteLoading.value = false
            }
        }
    }

    override fun dismissFirstSearchCelebration() {
        showFirstSearchCelebration.value = false
    }

    init {
        componentScope.safeLaunch(errorHandler = errorHandler, finally = { isLoading.value = false }) {
            updateWord()
        }
    }

    private suspend fun updateWord() {
        isLoading.value = true
        tryLoadWordDetails()
        isLoading.value = false
    }

    private suspend fun DefaultWordDetailsComponent.tryLoadWordDetails() {
        try {
            wordDetails.value = dictionaryRepository.getWordDetails(word)
            onWordLoaded()
            // Check if this is the first successful search and show celebration
            checkAndShowFirstSearchCelebration()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorHandler.handle(e, TAG, showError = false)
            val failure = e.toLookupFailure()
            AnalyticsEvents.trackWordDetailsLoadFailed(analytics, word, searchSource, failure)
            trackSuggestionSearch(failure.resultStatus, failure.errorType)
//            tryToLoadFromFavorites()
        }
    }

    /** Opened words go to the recent list; failed loads do not. */
    private suspend fun onWordLoaded() {
        trackSuggestionSearch(SearchResultStatus.FOUND, errorType = null)
        try {
            dictionaryRepository.storeToLatestSearch(word)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorHandler.handle(e, TAG, showError = false)
        }
    }

    /**
     * A Home suggestion chip opens this screen directly, so this is where that
     * search completes. Other sources are not searches (search results were
     * already reported by the search screen).
     */
    private fun trackSuggestionSearch(status: SearchResultStatus, errorType: SearchErrorType?) {
        if (searchSource != HomeComponent.SEARCH_SOURCE_HOME_SUGGESTION) return
        AnalyticsEvents.trackWordSearched(
            analytics = analytics,
            word = normalizeSearchQuery(word),
            resultStatus = status,
            trigger = SearchTrigger.SUGGESTION_TAP,
            searchSource = searchSource,
            errorType = errorType,
        )
    }

    private suspend fun checkAndShowFirstSearchCelebration() {
        try {
            val hasCompletedFirstSearch = settingsRepository.hasCompletedFirstSearch()
            if (!hasCompletedFirstSearch) {
                // This is the user's first successful word lookup!
                showFirstSearchCelebration.value = true
                settingsRepository.setFirstSearchCompleted(true)

                // Calculate time since install for analytics
                val installTime = settingsRepository.getInstallTime()
                val currentTime = Clock.System.now().toEpochMilliseconds()
                val timeSinceInstall = if (installTime > 0) currentTime - installTime else 0L

                // Track the celebration shown event with parameters
                AnalyticsEvents.trackFirstSearchCelebrationShown(
                    analytics = analytics,
                    searchSource = searchSource,
                    timeSinceInstallMs = timeSinceInstall
                )
            }
        } catch (e: Exception) {
            Napier.e { "Error checking first search celebration: ${e.message}" }
        }
    }

    private suspend fun DefaultWordDetailsComponent.tryToLoadFromFavorites() {
        if (subscriptionManager.isPremiumUser() && fromLocal) {
            Napier.d { "Trying to load word details from favorites" }
            val favoriteWordDetails = dictionaryRepository.getFavoriteWordDetails(word)
            if (favoriteWordDetails != null) {
                wordDetails.value = favoriteWordDetails
            } else {
                Napier.w { "Favorite word details not found" }
            }
        } else {
            onPremiumFeatureClicked()
        }
    }

    override fun getScreenName(): String = "word_details"

    private companion object {
        const val TAG = "WordDetailsComponent"
    }
}
