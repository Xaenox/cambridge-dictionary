import home.WordOfTheDay
import search.Filter
import search.SearchResult

class DictionaryRepository {

    private val localStorage = LocalStorage

    suspend fun search(query: String, filter: List<Filter>): List<SearchResult> {
        return emptyList()
    }

    suspend fun getLatestSearch(amountOfWords: Int = 15): List<String> {
        return localStorage.getLatestWords().take(amountOfWords)
    }

    suspend fun getListOfFilters(): List<Filter> {
        return listOf(
            Filter("Noun"), Filter("Adjectives"), Filter("Verb")
        )
    }

    suspend fun getWordOfTheDay(): WordOfTheDay {
        return WordOfTheDay(
            title = "flabbergast",
            description = "to surprise someone so much that they do not know what to say or do",
            type = "verb"
        )
    }

}