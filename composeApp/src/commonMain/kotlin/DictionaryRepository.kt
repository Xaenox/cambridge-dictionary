import favorites.Favorites
import favorites.Favorites.Companion.toWordDetails
import home.DailyQuiz
import home.WordOfTheDay
import home.api.convertToWordOfTheDay
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import search.Filter
import search.LookupFailure
import search.SearchResult
import search.SearchResultList
import search.api.convertToSearchResults
import search.normalizeSearchQuery
import search.toLookupFailure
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
     * Suggestions for a trimmed, lowercased [query], with a case-insensitive exact
     * match moved to the first position.
     *
     * The autocomplete API can omit the exact word (for example "love"), so when no
     * suggestion matches, the dictionary entry for the query itself is looked up:
     * - no suggestions: that lookup is the whole answer. Only HTTP 404 means "no
     *   such word"; 5xx, network and malformed responses propagate as errors.
     * - some suggestions: the lookup only adds to them. It is bounded by
     *   [EXACT_LOOKUP_TIMEOUT_MILLIS] and any failure keeps the suggestions.
     *
     * Empty suggestion lists are neither cached nor read from the cache: 1.4.1
     * stored them for a week, and they would hide suggestions the server has now.
     */
    suspend fun search(query: String, filter: List<Filter>): SearchResultList {
        val normalizedQuery = normalizeSearchQuery(query)
        val suggestions = cachedSuggestions(normalizedQuery) ?: fetchSuggestions(normalizedQuery)
        return withExactMatch(normalizedQuery, suggestions.list)
    }

    private suspend fun cachedSuggestions(query: String): SearchResultList? =
        cacheStorage.getCachedSearch(query)?.convertToSearchResults()?.takeIf { it.list.isNotEmpty() }

    private suspend fun fetchSuggestions(query: String): SearchResultList {
        val response = remoteStorage.search(query)
        val results = response.convertToSearchResults()
        if (results.list.isNotEmpty()) cacheStorage.cacheSearch(query, response)
        return results
    }

    private suspend fun withExactMatch(query: String, suggestions: List<SearchResult>): SearchResultList {
        val (exactMatches, others) = suggestions.partition { it.word.equals(query, ignoreCase = true) }
        if (exactMatches.isNotEmpty()) return SearchResultList(exactMatches + others)

        val exactEntry = if (others.isEmpty()) {
            lookupExactEntry(query)
        } else {
            withTimeoutOrNull(EXACT_LOOKUP_TIMEOUT_MILLIS) { lookupSupplementalEntry(query) }
        }
        return SearchResultList(listOfNotNull(exactEntry?.toSearchResult()) + others)
    }

    /** The only source of a result: a missing word is empty, any other failure propagates. */
    private suspend fun lookupExactEntry(query: String): WordDetails? = try {
        getWordDetails(query)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (e.toLookupFailure() != LookupFailure.NotFound) throw e
        Logger.d("No dictionary entry for the query (HTTP 404)", tag = TAG)
        null
    }

    /** Adds to suggestions already found, so a failure only drops the extra entry. */
    private suspend fun lookupSupplementalEntry(query: String): WordDetails? = try {
        getWordDetails(query)
    } catch (e: CancellationException) {
        throw e // Includes the timeout of withTimeoutOrNull.
    } catch (e: Exception) {
        Logger.d("Exact lookup failed, keeping suggestions (${e::class.simpleName})", tag = TAG)
        null
    }

    private fun WordDetails.toSearchResult() = SearchResult(
        word = word,
        explanation = explanation.firstOrNull()?.explanation.orEmpty(),
        type = type,
        pronounceURI = pronounceURI,
    )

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

    /**
     * Word details by trimmed, lowercased [word], from the cache or the API. Display
     * spelling comes from the response. 1.4.1 cached entries under the word as passed
     * in, so that key is still read when it differs from the normalized one.
     */
    suspend fun getWordDetails(word: String): WordDetails {
        val normalizedWord = normalizeSearchQuery(word)
        val cached = cacheStorage.getCachedWordDetails(normalizedWord)
            ?: word.takeIf { it != normalizedWord }?.let { cacheStorage.getCachedWordDetails(it) }
        val response = cached ?: remoteStorage.getWordDetails(normalizedWord).also {
            cacheStorage.cacheWordDetails(normalizedWord, it)
        }
        return response.convertToWordDetails(localStorage.checkIsInFavorites(normalizedWord))
    }

    suspend fun clearCache() {
        cacheStorage.clearCache()
    }

    private companion object {
        const val TAG = "DictionaryRepository"

        // Budget for the exact lookup that only adds to suggestions already on hand.
        const val EXACT_LOOKUP_TIMEOUT_MILLIS = 3_000L
    }
}
