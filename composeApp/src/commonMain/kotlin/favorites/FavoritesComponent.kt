package favorites

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import favorites.FavoritesList.Companion.toFavoritesList
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch


interface FavoritesComponent {

    val favoritesWord: Value<FavoritesList>

    fun onSwipeLeft(word: String)

    fun openSearch()

    fun onWordClicked(word: String)

    fun onPronounceClicked(word: Favorites)

    fun onBackPressed()

    sealed interface Output {
        data object OnSearchClicked : Output

        data class OnWordClicked(val word: String) : Output

        data object OnBackPressed : Output
    }
}

class DefaultFavoritesComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val onOutput: OnOutput<FavoritesComponent.Output>
) : FavoritesComponent, ComponentContext by componentContext {
    override val favoritesWord: MutableValue<FavoritesList> = MutableValue(FavoritesList.empty())

    override fun onSwipeLeft(word: String) {
        componentScope.safeLaunch {
            dictionaryRepository.removeFromFavorite(word)
            updateWordList()
        }
    }

    override fun onPronounceClicked(word: Favorites) {
        TODO("Not yet implemented")
    }

    override fun openSearch() {
        onOutput(FavoritesComponent.Output.OnSearchClicked)
    }

    override fun onWordClicked(word: String) {
        onOutput(FavoritesComponent.Output.OnWordClicked(word))
    }

    override fun onBackPressed() {
        onOutput(FavoritesComponent.Output.OnBackPressed)
    }

    init {
        componentScope.safeLaunch {
            updateWordList()
        }
    }

    private suspend fun updateWordList() {
        favoritesWord.value = dictionaryRepository.getFavorites().toFavoritesList()
    }

}
