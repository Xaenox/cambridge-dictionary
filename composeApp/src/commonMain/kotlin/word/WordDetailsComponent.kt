package word

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import search.SearchComponent
import search.SearchResult
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface WordDetailsComponent {

    val wordDetails: Value<WordDetails>
    fun onSearchClicked()

    fun onRelatedWordClicked(word: String)

    fun onAddToFavoriteClicked()

    fun onRemoveFromFavoriteClicked()

    sealed interface Output {
        data class OnWordClicked(val word: String) : Output

        data object OnSearchClicked : Output
    }

}

class DefaultWordDetailsComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val word: String,
    private val onOutput: OnOutput<WordDetailsComponent.Output>
) : ComponentContext by componentContext, WordDetailsComponent {
    override val wordDetails: MutableValue<WordDetails> = MutableValue(WordDetails.emptyWord())
    override fun onSearchClicked() {
        onOutput(WordDetailsComponent.Output.OnSearchClicked)
    }

    override fun onRelatedWordClicked(word: String) {
        onOutput(WordDetailsComponent.Output.OnWordClicked(word))
    }

    override fun onAddToFavoriteClicked() {
        componentScope.safeLaunch {
            dictionaryRepository.addToFavorite(word)
            updateWord()
        }
    }

    override fun onRemoveFromFavoriteClicked() {
        componentScope.safeLaunch {
            dictionaryRepository.addToFavorite(word)
            updateWord()
        }
    }

    init {
        componentScope.safeLaunch {
            updateWord()
        }
    }

    private suspend fun updateWord() {
        wordDetails.value = dictionaryRepository.getWordDetails(word)
    }

}