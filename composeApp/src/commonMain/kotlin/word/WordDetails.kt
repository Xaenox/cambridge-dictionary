package word

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class WordDetails(
    val word: String,
    val type: String,
    val pronounce: String,
    val explanation: String,
    val examples: List<WordUsageExamples>,
    val relatedWords: List<String>,
    val isFavorites: Boolean
) {
    companion object {
        fun emptyWord() = WordDetails("", "", "", "", emptyList(), emptyList(), false)
    }
}

@Serializable
data class WordUsageExamples(
    val sentence: String,
    val date: Instant,
    val source: String
)
