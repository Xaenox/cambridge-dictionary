package storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import favorites.Favorites
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalStorage(
    private val preferencesDataStore: DataStore<Preferences>,
    private val cachesDataStore: DataStore<Preferences>
) {
    private val favoriteKey = stringSetPreferencesKey("DictionaryAppListOfFavorites")
    private val searchHistoryKey = stringPreferencesKey("DictionaryAppListOfSearches")

    suspend fun storeToLatestSearch(word: String) {
        preferencesDataStore.edit {
            val queueSearch = it[searchHistoryKey]?.let { encodedQueue ->
                Json.decodeFromString<MutableList<String>>(encodedQueue)
            } ?: mutableListOf()
            if (queueSearch.size > MAX_HISTORY_SIZE) queueSearch.removeAt(queueSearch.lastIndex)
            queueSearch.add(0, word)
            it[searchHistoryKey] = Json.encodeToString(queueSearch)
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
        return preferencesDataStore.data.first()[favoriteKey]?.contains(word.lowercase()) ?: false
    }

    suspend fun addToFavorites(word: Favorites) {
        val wordKey = stringPreferencesKey(word.word.lowercase())
        preferencesDataStore.edit {
            val setOfFavorites =
                it[favoriteKey]?.toMutableSet() ?: mutableSetOf()
            setOfFavorites.add(word.word)
            it[favoriteKey] = setOfFavorites.toSet()
            it[wordKey] = Json.encodeToString(word)
        }
    }

    suspend fun removeFromFavorites(word: String) {
        val wordKey = stringPreferencesKey(word.lowercase())
        preferencesDataStore.edit {
            val setOfFavorites =
                it[favoriteKey]?.toMutableSet() ?: mutableSetOf()
            setOfFavorites.remove(word)
            it[favoriteKey] = setOfFavorites
            it[wordKey] = ""
        }
    }

    suspend fun getAllFavorites(): List<Favorites> {
        return preferencesDataStore.data.first().let {
            it[favoriteKey]?.mapNotNull { word ->
                val wordKey = stringPreferencesKey(word)
                it[wordKey]?.takeIf { str -> str.isNotEmpty() }?.let { encodedString ->
                    Json.decodeFromString<Favorites>(encodedString)
                }
            }
        } ?: emptyList()
    }

    suspend fun getFavoriteByWord(word: String): Favorites? {
        val wordKey = stringPreferencesKey(word)
        return preferencesDataStore.data.first().let { preferences ->
            preferences[wordKey]?.takeIf { it.isNotEmpty() }?.let { encodedString ->
                Json.decodeFromString<Favorites>(encodedString)
            }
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
