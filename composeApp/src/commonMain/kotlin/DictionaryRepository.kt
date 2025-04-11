import favorites.Favorites
import favorites.Favorites.Companion.toWordDetails
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import io.github.aakira.napier.Napier
import search.Filter
import search.SearchResultList
import search.api.convertToSearchResults
import storage.CacheStorage
import storage.LocalStorage
import storage.RemoteStorage
import word.WordDetails
import word.api.convertToWordDetails

class DictionaryRepository(
    private val localStorage: LocalStorage,
    private val remoteStorage: RemoteStorage,
    private val cacheStorage: CacheStorage
) {

    suspend fun search(query: String, filter: List<Filter>): SearchResultList {
        // Try to get from cache first
        cacheStorage.getCachedSearch(query)?.let {
            return it.convertToSearchResults()
        }

        // If not in cache, fetch from remote
        val response = remoteStorage.search(query)
        cacheStorage.cacheSearch(query, response)
        return response.convertToSearchResults()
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
        // Try to get from cache first
        cacheStorage.getCachedWordOfDay()?.let {
            return it.convertToWordOfTheDay()
        }

        // If not in cache, fetch from remote
        val response = remoteStorage.getWordOfTheDay()
        cacheStorage.cacheWordOfDay(response)
        return response.convertToWordOfTheDay()
    }

    suspend fun getFavorites(): List<Favorites> {
        return localStorage.getAllFavorites()
    }

    suspend fun addToFavorite(word: String, type: String, pronounceURI: String) {
        // Get full word details first
        val wordDetails = getWordDetails(word)
        // Convert to Favorites and store
        localStorage.addToFavorites(Favorites.fromWordDetails(wordDetails))
    }

    suspend fun removeFromFavorite(word: String) {
        localStorage.removeFromFavorites(word)
    }

    suspend fun getFavoriteWordDetails(word: String): WordDetails? {
        val favorite = localStorage.getFavoriteByWord(word)
            ?: throw IllegalStateException("Word $word not found in favorites")
        return toWordDetails(favorite)
    }

    // Combine data from remote and from local storage with caching
    suspend fun getWordDetails(word: String): WordDetails {
        // Try to get from cache
        cacheStorage.getCachedWordDetails(word)?.let {
            return it.convertToWordDetails(localStorage.checkIsInFavorites(word))
        }

        // If not in cache, fetch from remote
        val response = remoteStorage.getWordDetails(word)
        cacheStorage.cacheWordDetails(word, response)
        return response.convertToWordDetails(localStorage.checkIsInFavorites(word))
    }

    suspend fun clearCache() {
        cacheStorage.clearCache()
    }
}
