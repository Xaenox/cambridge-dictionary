package home.api

import home.WordOfTheDay
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class WordOfTheDayResponse(
    @SerialName("word_with_mean") val wordWithMean: WordWithMean,
    val url: Url
)

@Serializable
data class WordWithMean(
    val word: Word,
    val mean: Mean,
    val pos: String
)

@Serializable
data class Word(
    val value: String
)

@Serializable
data class Mean(
    val text: String
)

@Serializable
data class Url(
    val url: String
)

fun WordOfTheDayResponse.convertToWordOfTheDay() = WordOfTheDay(
    word = wordWithMean.word.value,
    explanation = wordWithMean.mean.text,
    type = wordWithMean.pos
)