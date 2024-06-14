import home.WordOfTheDay

class DictionaryRepository {

    suspend fun refreshLatestSearch(): List<String> {
        return emptyList()
    }

    suspend fun getWordOfTheDay(): WordOfTheDay {
        return WordOfTheDay(
            title = "flabbergast",
            description = "to surprise someone so much that they do not know what to say or do",
            type = "verb"
        )
    }

}