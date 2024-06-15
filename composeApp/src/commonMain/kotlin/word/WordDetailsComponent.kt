package word

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import utils.componentScope
import utils.safeLaunch

interface WordDetailsComponent {

    val wordDetails: Value<WordDetails>
    fun onSearchClicked()

    fun onRelatedWordClicked(word: String)

    fun onAddToFavoriteClicked()

    fun onRemoveFromFavoriteClicked()

}

class DefaultWordDetailsComponent(
    componentContext: ComponentContext,
    private val word: String,
    private val dictionaryRepository: DictionaryRepository,
) : ComponentContext by componentContext, WordDetailsComponent {
    override val wordDetails: MutableValue<WordDetails> = MutableValue(WordDetails.emptyWord())
    override fun onSearchClicked() {
        TODO("Not yet implemented")
    }

    override fun onRelatedWordClicked(word: String) {
        TODO("Not yet implemented")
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