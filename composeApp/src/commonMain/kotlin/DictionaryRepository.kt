import favorites.Favorites
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import search.Filter
import search.SearchResult
import search.SearchResultList
import search.api.convertToSearchResults
import utils.ErrorException
import word.api.convertToWordDetails

class DictionaryRepository(
    private val localStorage: LocalStorage,
    private val remoteStorage: RemoteStorage
) {

    suspend fun search(query: String, filter: List<Filter>): SearchResultList {
        return try {
            remoteStorage.search(query).convertToSearchResults()
        }catch (e: ErrorException) {
            SearchResultList(listOf(SearchResult(e.code, e.message.orEmpty(), "", null)))
        } catch (e: Exception) {
            SearchResultList(listOf(SearchResult("Smth went wrong", e.message.orEmpty(), "", null)))
        }

    }

    suspend fun storeToLatestSearch(word: String) {
        localStorage.storeToLatestSearch(word)
    }

    suspend fun getLatestSearch(amountOfWords: Int = 15): List<String> {
        return localStorage.getLatestWords().toSet().take(amountOfWords)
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
        return try {
            remoteStorage.getWordOfTheDay().convertToWordOfTheDay()
        } catch (e: ErrorException) {
            WordOfTheDay(e.code, e.customErrorMessage, "")
        } catch (e: Exception) {
            WordOfTheDay.emptyWord()
        }
    }

    suspend fun getFavorites(): List<Favorites> {
        return localStorage.getAllFavorites()
    }

    suspend fun addToFavorite(word: String, type: String, pronounceURI: String) {
        localStorage.addToFavorites(Favorites(word, type, pronounceURI))
    }

    suspend fun removeFromFavorite(word: String) {
        localStorage.removeFromFavorites(word)
    }

    // Combine data from remote and from local storage
    suspend fun getWordDetails(word: String) =
        remoteStorage.getWordDetails(word).convertToWordDetails(
            localStorage.checkIsInFavorites(word)
        )

}