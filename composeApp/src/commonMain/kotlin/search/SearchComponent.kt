package search

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface SearchComponent {
    val searchQuery: Value<String>
    val searchResults: Value<List<SearchResult>>
    val filters: Value<List<Filter>>

    fun onSearchQueryChanged(query: String)

    fun onSearchCleared()

    fun onFilterClicked(filter: Filter)

    fun onSearchClicked(result: SearchResult)

    sealed interface Output {
        data class OnClickOnSearchResult(val word: String) : Output
    }
}

class DefaultSearchComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
    private val onOutput: OnOutput<SearchComponent.Output>
) : ComponentContext by componentContext, SearchComponent {
    override val searchQuery: MutableValue<String> = MutableValue("")
    override val searchResults: MutableValue<List<SearchResult>> = MutableValue(emptyList())
    override val filters: MutableValue<List<Filter>> = MutableValue(emptyList())

    private var searchJob: Job? = null

    override fun onSearchClicked(result: SearchResult) {
        onOutput(SearchComponent.Output.OnClickOnSearchResult(result.word))
    }

    override fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        searchJob?.cancel()
        searchJob = componentScope.safeLaunch {
            delay(SEARCH_DEBOUNCE)
            search(searchQuery.value).let {
                searchResults.value = it
            }
        }
    }

    override fun onFilterClicked(filter: Filter) {
        filters.value = filters.value.map {
            if (it == filter)
                filter.copy(isActive = !it.isActive)
            else
                it
        }
    }

    override fun onSearchCleared() {
        searchQuery.value = ""
        searchResults.value = emptyList()
    }

    private suspend fun search(query: String): List<SearchResult> {
        val result = dictionaryRepository.search(query, filters.value.filter { it.isActive })
        return result
    }

    init {
        componentScope.safeLaunch {
            filters.value = dictionaryRepository.getListOfFilters()
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE = 1000L
    }
}