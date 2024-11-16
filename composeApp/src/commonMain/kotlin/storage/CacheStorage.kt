import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import home.api.WordOfTheDayResponse
import search.api.SearchResponse
import word.api.WordDetailsResponse

class CacheStorage(
    private val localStorage: LocalStorage,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    private val cacheMutex = Mutex()
    
    suspend fun getCachedWordOfDay(): WordOfTheDayResponse? {
        return localStorage.getData(WORD_OF_DAY_KEY)?.let { cached ->
            json.decodeFromString<CachedData<WordOfTheDayResponse>>(cached)
                .takeIf { !isExpired(it, WORD_OF_DAY_CACHE_DURATION) }
                ?.data
        }
    }

    suspend fun cacheWordOfDay(response: WordOfTheDayResponse) {
        cacheMutex.withLock {
            val cachedData = CachedData(
                data = response,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
            localStorage.storeData(WORD_OF_DAY_KEY, json.encodeToString(cachedData))
        }
    }

    suspend fun getCachedSearch(query: String): SearchResponse? {
        return localStorage.getData(searchKey(query))?.let { cached ->
            json.decodeFromString<CachedData<SearchResponse>>(cached)
                .takeIf { !isExpired(it, SEARCH_CACHE_DURATION) }
                ?.data
        }
    }

    suspend fun cacheSearch(query: String, response: SearchResponse) {
        cacheMutex.withLock {
            val cachedData = CachedData(
                data = response,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
            localStorage.storeData(searchKey(query), json.encodeToString(cachedData))
        }
    }

    suspend fun getCachedWordDetails(word: String): WordDetailsResponse? {
        return localStorage.getData(wordDetailsKey(word))?.let { cached ->
            json.decodeFromString<CachedData<WordDetailsResponse>>(cached)
                .takeIf { !isExpired(it, WORD_DETAILS_CACHE_DURATION) }
                ?.data
        }
    }

    suspend fun cacheWordDetails(word: String, response: WordDetailsResponse) {
        cacheMutex.withLock {
            val cachedData = CachedData(
                data = response,
                timestamp = Clock.System.now().toEpochMilliseconds()
            )
            localStorage.storeData(wordDetailsKey(word), json.encodeToString(cachedData))
        }
    }

    suspend fun clearCache() {
        cacheMutex.withLock {
            localStorage.clearData(WORD_OF_DAY_KEY)
            // Clear other cached data as needed
        }
    }

    private fun isExpired(cachedData: CachedData<*>, duration: Long): Boolean {
        val now = Clock.System.now().toEpochMilliseconds()
        return (now - cachedData.timestamp) > duration
    }

    private fun searchKey(query: String) = "search_$query"
    private fun wordDetailsKey(word: String) = "word_details_$word"

    suspend fun clearWordDetails(word: String) {
        cacheMutex.withLock {
            localStorage.clearData(wordDetailsKey(word))
        }
    }

    suspend fun clearSearchCache() {
        cacheMutex.withLock {
            // Clear all search-related cache entries
            // This is a basic implementation - you may want to track search keys for more precise clearing
            localStorage.clearData(SEARCH_CACHE_PREFIX)
        }
    }

    companion object {
        private const val WORD_OF_DAY_KEY = "word_of_day_cache"
        private const val SEARCH_CACHE_PREFIX = "search_"
        private const val WORD_OF_DAY_CACHE_DURATION = 24 * 60 * 60 * 1000L // 24 hours
        private const val SEARCH_CACHE_DURATION = 7 * 24 * 60 * 60 * 1000L // 7 days
        private const val WORD_DETAILS_CACHE_DURATION = 30 * 24 * 60 * 60 * 1000L // 30 days
    }
}

@kotlinx.serialization.Serializable
private data class CachedData<T>(
    val data: T,
    val timestamp: Long
)
