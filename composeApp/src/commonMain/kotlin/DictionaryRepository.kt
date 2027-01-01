import favorites.Favorites
import favorites.Favorites.Companion.toWordDetails
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import kotlin.coroutines.cancellation.CancellationException
import search.Filter
import search.SearchResult
import search.SearchResultList
import search.api.convertToSearchResults
import search.normalizeSearchQuery
import storage.CacheStorage
import storage.LocalStorage
import storage.RemoteStorage
import utils.Logger
import word.WordDetails
import word.api.convertToWordDetails

class DictionaryRepository(
    private val localStorage: LocalStorage,
    private val remoteStorage: RemoteStorage,
    private val cacheStorage: CacheStorage
) {

    /**
     * Suggestions for a trimmed, lowercased [query]. The autocomplete API can omit
     * the exact word (for example "love" or "the"), so when no suggestion matches
     * the query exactly, the dictionary entry for the query itself is looked up and
     * put first. Empty suggestion lists are not cached, so a transient empty answer
     * is not replayed for a week.
     */
    suspend fun search(query: String, filter: List<Filter>): SearchResultList {
        val normalizedQuery = normalizeSearchQuery(query)
        val suggestions = cacheStorage.getCachedSearch(normalizedQuery)?.convertToSearchResults()
            ?: fetchSuggestions(normalizedQuery)
        return withExactMatch(normalizedQuery, suggestions)
    }

    private suspend fun fetchSuggestions(query: String): SearchResultList {
        val response = remoteStorage.search(query)
        val results = response.convertToSearchResults()
        if (results.list.isNotEmpty()) cacheStorage.cacheSearch(query, response)
        return results
    }

    private suspend fun withExactMatch(query: String, suggestions: SearchResultList): SearchResultList {
        if (suggestions.list.any { it.word.equals(query, ignoreCase = true) }) return suggestions
        val exactMatch = try {
            getWordDetails(query)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Expected for partial input and unknown words; the suggestions decide the result.
            Logger.d("No exact dictionary entry for the query (${e::class.simpleName})", tag = TAG)
            return suggestions
        }
        val exactResult = SearchResult(
            word = exactMatch.word,
            explanation = exactMatch.explanation.firstOrNull()?.explanation.orEmpty(),
            type = exactMatch.type,
            pronounceURI = exactMatch.pronounceURI,
        )
        return SearchResultList(listOf(exactResult) + suggestions.list)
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

    private companion object {
        const val TAG = "DictionaryRepository"
    }
}
