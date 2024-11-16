import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import favorites.Favorites
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalStorage(
    private val store: DataStore<Preferences>
) {
    private val favoriteKey = stringSetPreferencesKey("DictionaryAppListOfFavorites")
    private val searchHistoryKey = stringPreferencesKey("DictionaryAppListOfSearches")

    suspend fun storeToLatestSearch(word: String) {
        store.edit {
            val queueSearch = it[searchHistoryKey]?.let { encodedQueue ->
                Json.decodeFromString<MutableList<String>>(encodedQueue)
            } ?: mutableListOf()
            if (queueSearch.size > MAX_HISTORY_SIZE) queueSearch.removeLast()
            queueSearch.add(0, word)
            it[searchHistoryKey] = Json.encodeToString(queueSearch)
        }
    }

    suspend fun getLatestWords(): List<String> {
        return store.data.map {
            val queueSearch = it[searchHistoryKey]?.let { encodedQueue ->
                Json.decodeFromString<MutableList<String>>(encodedQueue)
            } ?: mutableListOf()
            queueSearch.toList()
        }.first()
    }

    suspend fun checkIsInFavorites(word: String): Boolean {
        return store.data.first()[favoriteKey]?.contains(word) ?: false
    }

    suspend fun addToFavorites(word: Favorites) {
        val wordKey = stringPreferencesKey(word.word)
        store.edit {
            val setOfFavorites =
                it[favoriteKey]?.toMutableSet() ?: mutableSetOf()
            setOfFavorites.add(word.word)
            it[favoriteKey] = setOfFavorites.toSet()
            it[wordKey] = Json.encodeToString(word)
        }
    }

    suspend fun removeFromFavorites(word: String) {
        val wordKey = stringPreferencesKey(word)
        store.edit {
            val setOfFavorites =
                it[favoriteKey]?.toMutableSet() ?: mutableSetOf()
            setOfFavorites.remove(word)
            it[favoriteKey] = setOfFavorites
            it[wordKey] = ""
        }
    }

    suspend fun getAllFavorites(): List<Favorites> {
        return store.data.first().let {
            it[favoriteKey]?.mapNotNull { word ->
                val wordKey = stringPreferencesKey(word)
                it[wordKey]?.takeIf { str -> str.isNotEmpty() }?.let { encodedString ->
                    Json.decodeFromString<Favorites>(encodedString)
                }
            }
        } ?: emptyList()
    }

    suspend fun storeData(key: String, data: String) {
        store.edit { preferences ->
            preferences[stringPreferencesKey(key)] = data
        }
    }

    suspend fun getData(key: String): String? {
        return store.data.map { preferences ->
            preferences[stringPreferencesKey(key)]
        }.first()
    }

    suspend fun clearData(key: String) {
        store.edit { preferences ->
            preferences.remove(stringPreferencesKey(key))
        }
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 50
    }

}
