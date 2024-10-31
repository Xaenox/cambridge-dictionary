class LocalStorage {

    suspend fun saveWordToHistory(word: String) {

    }

    suspend fun getLatestWords(): List<String> {
        // return history sorted by date of adding
        return listOf("test", "oblivion", "viper")
    }

    suspend fun checkIsInFavorites(word: String) = false

}