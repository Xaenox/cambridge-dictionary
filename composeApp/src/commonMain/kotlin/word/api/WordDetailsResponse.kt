package word.api

import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import word.WordDetails
import word.WordUsageExamples

@Serializable
data class WordDetailsResponse(
    val word: String,
    val pos: List<String>,
    val pronunciation: List<Pronunciation>,
    val definition: List<Definition>
)

@Serializable
data class Pronunciation(
    val lang: String,
    val url: String,
    val pron: String
)

@Serializable
data class Definition(
    val id: String,
    val pos: String,
    val source: String,
    val meaning: Meaning,
    val example: List<Example>?
)

@Serializable
data class Meaning(
    val text: String
)

@Serializable
data class Example(
    val id: Int,
    val text: String
)

fun WordDetailsResponse.convertToWordDetails(isFavorites: Boolean) = WordDetails(
    word = word,
    type = pos.joinToString { "$it, " },
    pronounce = pronunciation.map { it.pron }.first(),
    pronounceURI = pronunciation.map { it.url }.first(),
    explanation = definition.map { it.meaning.text }.joinToString { "$it" },
    examples = definition.flatMap { definition ->
        definition.example?.map {
            WordUsageExamples(
                sentence = it.text,
                source = definition.source,
                date = Clock.System.now()
            )
        } ?: emptyList()
    }.take(5),
    relatedWords = listOf("No related words in API"),
    isFavorites = isFavorites
)