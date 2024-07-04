package favorites

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import favorites.FavoritesList.Companion.toFavoritesList
import search.SearchComponent
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch


interface FavoritesComponent {

    val favouritesWord: Value<FavoritesList>

    fun onSwipeLeft(word: String)

    fun onSearchClicked()

    fun onWordClicked(word: String)

    sealed interface Output {
        data object OnSearchClicked : Output

        data class OnWordClicked(val word: String) : Output
    }
}

class DefaultFavoritesComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val onOutput: OnOutput<FavoritesComponent.Output>
) : FavoritesComponent, ComponentContext by componentContext {
    override val favouritesWord: MutableValue<FavoritesList> = MutableValue(FavoritesList.empty())


    override fun onSwipeLeft(word: String) {
        componentScope.safeLaunch {
            dictionaryRepository.removeFromFavorite(word)
            updateWordList()
        }
    }

    override fun onSearchClicked() {
        onOutput(FavoritesComponent.Output.OnSearchClicked)
    }

    override fun onWordClicked(word: String) {
        onOutput(FavoritesComponent.Output.OnWordClicked(word))
    }

    init {
        componentScope.safeLaunch {
            updateWordList()
        }
    }

    private suspend fun updateWordList() {
        favouritesWord.value = dictionaryRepository.getFavorites().toFavoritesList()
    }

}
