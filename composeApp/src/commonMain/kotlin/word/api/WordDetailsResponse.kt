package word.api

import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import word.WordDetails
import word.WordExplanation
import word.WordUsageExamples
import word.VerbForm
import word.formatPartsOfSpeech

@Serializable
data class WordDetailsResponse(
    val word: String,
    val pos: List<String>,
    val pronunciation: List<Pronunciation>,
    val definition: List<Definition>,
    val verbs: List<Verb>? = null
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

@Serializable
data class Verb(
    val id: Int,
    val type: String,
    val type_name: String,
    val text: String
)

fun WordDetailsResponse.convertToWordDetails(isFavorites: Boolean) = WordDetails(
    word = word,
    type = formatPartsOfSpeech(pos),
    pronounce = pronunciation.map { it.pron }.first(),
    pronounceURI = pronunciation.map { it.url }.first(),
    explanation = definition.map { definition ->
        WordExplanation(definition.meaning.text, definition.example?.map {
            WordUsageExamples(
                sentence = it.text,
                source = definition.source,
            )
        } ?: emptyList())
    },
    relatedWords = listOf("No related words in API"),
    isFavorites = isFavorites,
    verbs = verbs?.map { verb ->
        VerbForm(
            id = verb.id,
            type = verb.type,
            type_name = verb.type_name,
            text = verb.text
        )
    } ?: emptyList()
)