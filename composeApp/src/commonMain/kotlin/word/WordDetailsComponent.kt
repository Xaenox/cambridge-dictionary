package word

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import purchases.SubscriptionManager
import utils.MediaController
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface WordDetailsComponent {

    val wordDetails: Value<WordDetails>
    val isLoading: Value<Boolean>

    fun openSearch()

    fun onPronounceClicked()

    fun onBackPressed()

    fun onRelatedWordClicked(word: String)

    fun onAddToFavoriteClicked()

    fun onRemoveFromFavoriteClicked()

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
    private val mediaController: MediaController,
    private val subscriptionManager: SubscriptionManager,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<WordDetailsComponent.Output>
) : ComponentContext by componentContext, WordDetailsComponent {

    fun onPremiumFeatureClicked() {
        if (!subscriptionManager.isPremiumUser()) {
            onOutput(WordDetailsComponent.Output.ShowPaywall)
        }
        // else handle premium feature
    }
    override val wordDetails: MutableValue<WordDetails> = MutableValue(WordDetails.base(word))
    override val isLoading: MutableValue<Boolean> = MutableValue(true)
    override fun openSearch() {
        onOutput(WordDetailsComponent.Output.OnSearchClicked)
    }

    override fun onRelatedWordClicked(word: String) {
        onOutput(WordDetailsComponent.Output.OnWordClicked(word))
    }

    override fun onBackPressed() {
        onOutput(WordDetailsComponent.Output.OnBackPressed)
    }

    override fun onPronounceClicked() {
        componentScope.launch(Dispatchers.IO) {
            mediaController.stopSound()
            mediaController.playSound(wordDetails.value.pronounceURI)
        }
    }

    override fun onAddToFavoriteClicked() {
        componentScope.safeLaunch {
            dictionaryRepository.addToFavorite(
                word,
                wordDetails.value.type,
                wordDetails.value.pronounceURI
            )
            updateWord()
        }
    }

    override fun onRemoveFromFavoriteClicked() {
        componentScope.safeLaunch {
            dictionaryRepository.removeFromFavorite(word)
            updateWord()
        }
    }

    init {
        componentScope.safeLaunch(errorHandler = errorHandler) {
            updateWord()
        }
    }

    private suspend fun updateWord() {
        isLoading.value = true
        wordDetails.value = dictionaryRepository.getWordDetails(word)
        isLoading.value = false
    }
}
