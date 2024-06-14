package home

import kotlinx.serialization.Serializable

@Serializable
data class WordOfTheDay(
    val title: String,
    val description: String,
    var type: String
) {
    companion object {
        fun emptyWord() = WordOfTheDay("", "", "")
    }
}