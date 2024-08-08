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
        fun mockWord() = WordDetails(
            "word",
            "type",
            "pronounce",
            "explanation",
            listOf(WordUsageExamples.example()),
            listOf("a", "b", "c"),
            false
        )
    }
}

@Serializable
data class WordUsageExamples(
    val sentence: String,
    val date: Instant,
    val source: String
) {
    companion object {
        fun example() = WordUsageExamples("sentence", Instant.fromEpochSeconds(0), "source")
    }
}
