package word

import kotlinx.datetime.Instant
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormatBuilder
import kotlinx.datetime.format.MonthNames
import kotlinx.serialization.Serializable

@Serializable
data class WordDetails(
    val word: String,
    val type: String,
    val pronounce: String,
    val pronounceURI: String,
    val explanation: List<WordExplanation>,
    val relatedWords: List<String>,
    val isFavorites: Boolean
) {
    companion object {
        fun mockWord() = WordDetails(
            "word",
            "part of speech",
            "pronounce",
            "",
            listOf(WordExplanation("explanation", listOf(WordUsageExamples.example()))),
            listOf("word", "word", "word"),
            false
        )

        fun base(word: String) = WordDetails(
            word,
            "",
            "",
            "",
            emptyList(),
            emptyList(),
            false
        )
    }
}

@Serializable
data class WordExplanation(
    val explanation: String,
    val examples: List<WordUsageExamples>,
)

@Serializable
data class WordUsageExamples(
    val sentence: String,
    val source: String
) {

//    fun formattedDate(): String {
//        val customFormatter = DateTimeComponents.Format {
//            monthName(MonthNames.ENGLISH_ABBREVIATED)
//            chars(" ")
//            dayOfMonth()
//            chars(", ")
//            year()
//        }
//        return date.format(customFormatter)
//    }

    companion object {
        fun example() = WordUsageExamples("sentence", "source")
        fun empty() = WordUsageExamples("",  "")
    }
}
