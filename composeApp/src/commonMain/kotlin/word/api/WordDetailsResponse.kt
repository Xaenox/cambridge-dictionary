package word.api

import kotlinx.serialization.Serializable
import word.WordDetails

@Serializable
data class WordDetailsResponse(
    val word: String,
    val pos: List<String>,
    val verbs: String?,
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
    val id: Int,
    val pos: String,
    val meaning: Meaning,
    val example: List<Example>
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
    type = pos.joinToString { " " },
    pronounce = pronunciation.first().pron,
    explanation = "",
    examples = emptyList(),
    relatedWords = emptyList(),
    isFavorites = isFavorites
)