package favorites

import DictionaryRepository
import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnResume
import favorites.FavoritesList.Companion.toFavoritesList
import utils.AnalyticsScreenProvider
import utils.MediaController
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch


interface FavoritesComponent : AnalyticsScreenProvider {

    val favoritesWord: Value<FavoritesList>

    fun onSwipeLeft(word: String)

    fun openSearch()

    fun onWordClicked(word: String)

    fun onPronounceClicked(word: Favorites)

    fun onBackPressed()

    sealed interface Output {
        data object OnSearchClicked : Output

        data class OnWordClicked(val word: String, val fromLocal: Boolean = false) : Output

        data object OnBackPressed : Output
    }
}

class DefaultFavoritesComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val mediaController: MediaController,
    private val analytics: AnalyticsTracker,
    private val onOutput: OnOutput<FavoritesComponent.Output>
) : FavoritesComponent, ComponentContext by componentContext {
    override val favoritesWord: MutableValue<FavoritesList> = MutableValue(FavoritesList.empty())

    override fun onSwipeLeft(word: String) {
        componentScope.safeLaunch {
            dictionaryRepository.removeFromFavorite(word)
            // Track favorite removed event
            AnalyticsEvents.trackFavoriteRemoved(analytics, word)
            // Check if there are any favorites left and update user property
            val hasFavorites = dictionaryRepository.getFavorites().isNotEmpty()
            AnalyticsEvents.setHasFavorites(analytics, hasFavorites)
            updateWordList()
        }
    }

    override fun onPronounceClicked(word: Favorites) {
        // No audio for this word (the API sends none today): nothing to play or count.
        if (word.pronounceURI.isBlank()) return
        componentScope.safeLaunch {
            AnalyticsEvents.trackPronunciationPlayed(analytics, word.word)
            mediaController.stopSound()
            mediaController.playSound(word.pronounceURI)
        }
    }

    override fun openSearch() {
        onOutput(FavoritesComponent.Output.OnSearchClicked)
    }

    override fun onWordClicked(word: String) {
        // Track word opened from favorites list
        AnalyticsEvents.trackWordOpenedFromList(analytics, word, "favorites")
        onOutput(FavoritesComponent.Output.OnWordClicked(word ,true))
    }

    override fun onBackPressed() {
        onOutput(FavoritesComponent.Output.OnBackPressed)
    }

    init {
        lifecycle.doOnResume {
            componentScope.safeLaunch {
                updateWordList()
            }
        }
    }

    override fun getScreenName(): String = "favorites"

    private suspend fun updateWordList() {
        favoritesWord.value = dictionaryRepository.getFavorites().toFavoritesList()
    }
}
