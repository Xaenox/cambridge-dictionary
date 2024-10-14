import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

class LocalStorage(
    private val favoritesStore: DataStore<Preferences>
) {

    suspend fun saveWordToHistory(word: String) {

    }

    suspend fun getLatestWords(): List<String> {
        // return history sorted by date of adding
        return listOf("test", "oblivion", "viper")
    }

    suspend fun checkIsInFavorites(word: String) = false

    suspend fun addToFavorites(word: String) {

    }

    suspend fun removeFromFavorites(word: String) {

    }

    suspend fun getAllFavorites(): List<String> {

    }

}