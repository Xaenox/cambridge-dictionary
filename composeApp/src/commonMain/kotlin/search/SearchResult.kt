package search

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val title: String,
    val description: String,
    val type: String,
    val pronounceURI: String
)
