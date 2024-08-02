package home

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import kotlinx.coroutines.Job
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch


interface HomeComponent {

    val wordOfTheDay: Value<WordOfTheDay>
    val recentSearch: Value<List<String>>
    val dailyQuiz: Value<DailyQuiz>

    fun openSearch()

    sealed class Output {
        data object Search : Output()
    }

}

class DefaultHomeComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val onOutput: OnOutput<HomeComponent.Output>
) : HomeComponent, ComponentContext by componentContext {
    override val wordOfTheDay: MutableValue<WordOfTheDay> = MutableValue(WordOfTheDay.emptyWord())
    override val recentSearch: MutableValue<List<String>> = MutableValue(emptyList())
    override val dailyQuiz: MutableValue<DailyQuiz> = MutableValue(DailyQuiz.emptyQuiz())

    private var recentSearchUpdateJob: Job? = null

    override fun openSearch() {
        onOutput(HomeComponent.Output.Search)
    }

    init {
        lifecycle.doOnCreate {
            componentScope.safeLaunch {
                wordOfTheDay.value = dictionaryRepository.getWordOfTheDay()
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
