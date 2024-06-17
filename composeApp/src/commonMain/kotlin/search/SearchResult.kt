package search

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val word: String,
    val explanation: String,
    val type: String,
    val pronounceURI: String
)
