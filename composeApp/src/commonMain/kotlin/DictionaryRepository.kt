import favorites.Favorites
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import search.Filter
import search.SearchResult
import word.api.convertToWordDetails

class DictionaryRepository(
    private val localStorage: LocalStorage,
    private val remoteStorage: RemoteStorage
) {

    suspend fun search(query: String, filter: List<Filter>): List<SearchResult> {
        return listOf(
            SearchResult(
                "be",
                "to exist in a state of being",
                "Noun",
                "www.lamprof.com"
            ),
            SearchResult(
                "be",
                "to exist in a state of being",
                "Noun",
                "www.lamprof.com"
            ),
            SearchResult(
                "be",
                "to exist in a state of being",
                "Noun",
                "www.lamprof.com"
            ),
        )
    }

    suspend fun getLatestSearch(amountOfWords: Int = 15): List<String> {
        return localStorage.getLatestWords().take(amountOfWords)
    }

    suspend fun getListOfFilters(): List<Filter> {
        return listOf(
            Filter("Noun"), Filter("Adjectives"), Filter("Verb")
        )
    }

    suspend fun getDailyQuiz(): DailyQuiz {
        return DailyQuiz(
            question = "What does 'dearth' mean?",
            answers = listOf("abundance", "scarcity", "quantity", "quality"),
        )
    }

    suspend fun getWordOfTheDay(): WordOfTheDay {
        return remoteStorage.getWordOfTheDay().convertToWordOfTheDay()
    }

    suspend fun getFavorites(): List<Favorites> {
        val list = mutableListOf<Favorites>()
        repeat(10) {
            list.add(Favorites.mock())
        }
        return list
    }

    suspend fun addToFavorite(word: String) {
        // add to local storage
    }

    suspend fun removeFromFavorite(word: String) {
        // remove from local storage
    }

    // Combine data from remote and from local storage
    suspend fun getWordDetails(word: String) =
        remoteStorage.getWordDetails(word).convertToWordDetails(
            localStorage.checkIsInFavorites(word)
        )

}