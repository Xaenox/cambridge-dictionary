package search

import kotlinx.serialization.Serializable

@Serializable
data class Filter(
    val type: String,
    val isActive: Boolean = false
)

@Serializable
data class FilterList(
    val list: List<Filter>
) {
    companion object {
        fun empty() = FilterList(emptyList())

        fun List<Filter>.toFilterList() = FilterList(this)
    }
}