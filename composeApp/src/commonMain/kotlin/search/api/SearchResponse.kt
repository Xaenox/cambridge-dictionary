package search.api

import kotlinx.serialization.Serializable
import search.SearchResult
import search.SearchResultList


@Serializable
data class SearchResponse(
    val results: List<Result>
)

@Serializable
data class Result(
    val wordWithMean: WordWithMean,
    val pronunciation: List<Pronunciation>
)

@Serializable
data class WordWithMean(
    val word: Word,
    val mean: Mean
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
data class Pronunciation(
    val lang: String,
    val url: String,
    val pron: String
)

fun SearchResponse.convertToSearchResults() = SearchResultList(
    results.map {
        SearchResult(
            word = it.wordWithMean.word.value,
            explanation = it.wordWithMean.mean.text,
            type = "API DOES NOT PROVIDE TYPE",
            pronounceURI = it.pronunciation.first().url,
        )
    }
)