import favorites.Favorites
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import kotlinx.coroutines.CancellationException
import search.Filter
import search.SearchResult
import search.SearchResultList
import search.api.convertToSearchResults
import utils.ErrorException
import word.WordDetails
import word.api.convertToWordDetails

class DictionaryRepository(
    private val localStorage: LocalStorage,
    private val remoteStorage: RemoteStorage,
    private val cacheStorage: CacheStorage
) {

    suspend fun search(query: String, filter: List<Filter>): SearchResultList {
        return try {
            // Try to get from cache first
            cacheStorage.getCachedSearch(query)?.let {
                return it.convertToSearchResults()
            }
            
            // If not in cache, fetch from remote
            val response = remoteStorage.search(query)
            cacheStorage.cacheSearch(query, response)
            response.convertToSearchResults()
        } catch (e: ErrorException) {
            SearchResultList(listOf(SearchResult(e.code, e.message.orEmpty(), "", null)))
        } catch (e: CancellationException){
            throw e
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
            // Try to get from cache first
            cacheStorage.getCachedWordOfDay()?.let {
                return it.convertToWordOfTheDay()
            }
            
            // If not in cache, fetch from remote
            val response = remoteStorage.getWordOfTheDay()
            cacheStorage.cacheWordOfDay(response)
            response.convertToWordOfTheDay()
        }  catch (e: CancellationException){
            throw e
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

    // Combine data from remote and from local storage with caching
    suspend fun getWordDetails(word: String): WordDetails {
        return try {
            // Try to get from cache first
            cacheStorage.getCachedWordDetails(word)?.let {
                return it.convertToWordDetails(localStorage.checkIsInFavorites(word))
            }
            
            // If not in cache, fetch from remote
            val response = remoteStorage.getWordDetails(word)
            cacheStorage.cacheWordDetails(word, response)
            response.convertToWordDetails(localStorage.checkIsInFavorites(word))
        }  catch (e: CancellationException){
            throw e
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun clearCache() {
        cacheStorage.clearCache()
    }

    suspend fun clearWordCache(word: String) {
        cacheStorage.clearWordDetails(word)
    }

}
