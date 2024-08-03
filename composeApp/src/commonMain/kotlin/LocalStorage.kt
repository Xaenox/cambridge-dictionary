class LocalStorage {

    suspend fun saveWordToHistory(word: String) {

    }

    suspend fun getLatestWords(): List<String> {
        // return history sorted by date of adding
        return listOf("test", "test", "test", "test", "test", "test", "test")
    }

}