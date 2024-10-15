import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import favorites.Favorites
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LocalStorage(
    private val store: DataStore<Preferences>
) {
    val favoriteKey = stringSetPreferencesKey("DictionaryAppListOfFavorites")

    suspend fun saveWordToHistory(word: String) {

    }

    suspend fun getLatestWords(): List<String> {
        // return history sorted by date of adding
        return listOf("test", "oblivion", "viper")
    }

    suspend fun checkIsInFavorites(word: String): Boolean {
        var inFavorites = false
        store.edit {
            inFavorites = it[favoriteKey]?.contains(word) ?: false
        }
        return inFavorites
    }

    suspend fun addToFavorites(word: Favorites) {
        val wordKey = stringPreferencesKey(word.word)
        store.edit {
            val setOfFavorites =
                it[favoriteKey]?.let { set -> set as MutableSet<String> } ?: mutableSetOf()
            setOfFavorites.add(word.word)
            it[favoriteKey] = setOfFavorites.toSet()
            it[wordKey] = Json.encodeToString(word)
        }
    }

    suspend fun removeFromFavorites(word: String) {
        val wordKey = stringPreferencesKey(word)
        store.edit {
            val setOfFavorites =
                it[favoriteKey]?.let { set -> set as MutableSet<String> } ?: mutableSetOf()
            setOfFavorites.remove(word)
            it[favoriteKey] = setOfFavorites
            it[wordKey] = ""
        }
    }

    suspend fun getAllFavorites(): List<Favorites> {
        return store.data.map {
            it[favoriteKey]?.mapNotNull { word ->
                val wordKey = stringPreferencesKey(word)
                it[wordKey]?.takeIf { str -> str.isNotEmpty() }?.let { encodedString ->
                    Json.decodeFromString<Favorites>(encodedString)
                }
            } ?: emptyList()
        }.last()
    }

}