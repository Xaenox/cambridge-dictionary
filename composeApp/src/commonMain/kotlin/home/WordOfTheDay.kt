package home

import kotlinx.serialization.Serializable

@Serializable
data class WordOfTheDay(
    val word: String,
    val explanation: String,
    var type: String
) {
    companion object {
        fun emptyWord() = WordOfTheDay("", "", "")
    }
}