import home.WordOfTheDay

class DictionaryRepository {

    private val localStorage = LocalStorage

    suspend fun getLatestSearch(amountOfWords: Int = 15): List<String> {
        return localStorage.getLatestWords().take(amountOfWords)
    }

    suspend fun getWordOfTheDay(): WordOfTheDay {
        return WordOfTheDay(
            title = "flabbergast",
            description = "to surprise someone so much that they do not know what to say or do",
            type = "verb"
        )
    }

}