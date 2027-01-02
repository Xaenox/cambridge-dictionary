package storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import error.domain.ErrorHandler
import favorites.Favorites
import word.cleanPartsOfSpeech
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalStorage(
    private val preferencesDataStore: DataStore<Preferences>,
    private val cachesDataStore: DataStore<Preferences>,
    private val errorHandler: ErrorHandler
) {
    private val favoriteKey = stringSetPreferencesKey("DictionaryAppListOfFavorites")
    private val searchHistoryKey = stringPreferencesKey("DictionaryAppListOfSearches")

    /**
     * Moves [word] to the top of the recent list. Repeats of the same word (any
     * letter case) are removed, so they no longer push older words out of the list.
     */
    suspend fun storeToLatestSearch(word: String) {
        if (word.isBlank()) return
        preferencesDataStore.edit {
            val queueSearch = it[searchHistoryKey]?.let { encodedQueue ->
                Json.decodeFromString<List<String>>(encodedQueue)
            }.orEmpty()
            val updated = listOf(word) +
                queueSearch.filterNot { saved -> saved.equals(word, ignoreCase = true) }
            it[searchHistoryKey] = Json.encodeToString(updated.take(MAX_HISTORY_SIZE))
        }
    }

    suspend fun getLatestWords(): List<String> {
        return preferencesDataStore.data.map {
            val queueSearch = it[searchHistoryKey]?.let { encodedQueue ->
                Json.decodeFromString<MutableList<String>>(encodedQueue)
            } ?: mutableListOf()
            queueSearch.toList()
        }.first()
    }

    suspend fun checkIsInFavorites(word: String): Boolean {
        return preferencesDataStore.data.first()[favoriteKey]
            ?.any { it.equals(word, ignoreCase = true) } ?: false
    }

    suspend fun addToFavorites(word: Favorites) {
        val normalizedWord = word.word.lowercase()
        preferencesDataStore.edit { preferences ->
            val favorites = preferences[favoriteKey].orEmpty()
                .filterNot { it.equals(normalizedWord, ignoreCase = true) }.toSet()
            preferences[favoriteKey] = favorites + normalizedWord
            preferences[stringPreferencesKey(normalizedWord)] = Json.encodeToString(word)
        }
    }

    suspend fun removeFromFavorites(word: String) {
        preferencesDataStore.edit { preferences ->
            val favorites = preferences[favoriteKey].orEmpty()
            val matchingWords = favorites.filter { it.equals(word, ignoreCase = true) }
            preferences[favoriteKey] = favorites - matchingWords.toSet()
            (matchingWords + word + word.lowercase()).forEach { key ->
                preferences.remove(stringPreferencesKey(key))
            }
        }
    }

    suspend fun getAllFavorites(): List<Favorites> {
        val preferences = preferencesDataStore.data.first()
        return preferences[favoriteKey].orEmpty()
            .distinctBy { it.lowercase() }
            .mapNotNull { word -> readFavorite(preferences, word) }
    }

    suspend fun getFavoriteByWord(word: String): Favorites? {
        val preferences = preferencesDataStore.data.first()
        val storedWord = preferences[favoriteKey]
            ?.firstOrNull { it.equals(word, ignoreCase = true) } ?: word
        return readFavorite(preferences, storedWord)
    }

    private suspend fun readFavorite(preferences: Preferences, word: String): Favorites? {
        val encoded = preferences[stringPreferencesKey(word.lowercase())]
            ?: preferences[stringPreferencesKey(word)]
        if (encoded.isNullOrEmpty()) return null
        return try {
            Json.decodeFromString<Favorites>(encoded).let { it.copy(type = cleanPartsOfSpeech(it.type)) }
        } catch (error: SerializationException) {
            // Report without attaching the saved word or JSON payload to crash reports.
            errorHandler.handle(
                IllegalStateException("Cannot decode a saved favorite (${error::class.simpleName})"),
                tag = "LocalStorage",
                showError = false,
            )
            null
        }
    }

    suspend fun storeCacheData(key: String, data: String) {
        cachesDataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = data
        }
    }

    suspend fun getCacheData(key: String): String? {
        return cachesDataStore.data.map { preferences ->
            preferences[stringPreferencesKey(key)]
        }.first()
    }

    suspend fun clearData(key: String) {
        preferencesDataStore.edit { preferences ->
            preferences.remove(stringPreferencesKey(key))
        }
    }

    suspend fun clearCache() {
        preferencesDataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // Int preferences methods
    suspend fun getInt(key: String, defaultValue: Int = 0): Int {
        return preferencesDataStore.data.map { preferences ->
            preferences[intPreferencesKey(key)] ?: defaultValue
        }.first()
    }

    suspend fun putInt(key: String, value: Int) {
        preferencesDataStore.edit { preferences ->
            preferences[intPreferencesKey(key)] = value
        }
    }

    // Boolean preferences methods
    suspend fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return preferencesDataStore.data.map { preferences ->
            preferences[booleanPreferencesKey(key)] ?: defaultValue
        }.first()
    }

    suspend fun putBoolean(key: String, value: Boolean) {
        preferencesDataStore.edit { preferences ->
            preferences[booleanPreferencesKey(key)] = value
        }
    }

    suspend fun getLong(key: String, defaultValue: Long): Long {
        return preferencesDataStore.data.map { preferences ->
            preferences[longPreferencesKey(key)] ?: defaultValue
        }.first()
    }

    suspend fun putLong(key: String, value: Long) {
        preferencesDataStore.edit { preferences ->
            preferences[longPreferencesKey(key)] = value
        }
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 50
    }

}
