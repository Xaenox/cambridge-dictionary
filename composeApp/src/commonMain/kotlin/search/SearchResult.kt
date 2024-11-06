package search

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val word: String,
    val explanation: String,
    val type: String,
    val pronounceURI: String?
)

@Serializable
data class SearchResultList(
    val list: List<SearchResult>
) {
    companion object {
        fun empty() = SearchResultList(emptyList())

        fun mock() = SearchResultList(
            listOf(
                SearchResult(
                    "be",
                    "to exist in a state of being",
                    "Noun",
                    "www.lamprof.com"
                ),
                SearchResult(
                    "be",
                    "to exist in a state of being",
                    "Noun",
                    "www.lamprof.com"
                ),
                SearchResult(
                    "be",
                    "to exist in a state of being",
                    "Noun",
                    "www.lamprof.com"
                ),
            )
        )

        fun List<SearchResult>.toSearchResultList() = SearchResultList(this)
    }
}