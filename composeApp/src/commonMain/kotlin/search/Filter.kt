package search

import kotlinx.serialization.Serializable

@Serializable
data class Filter(
    val type: String,
    val isActive: Boolean = false
)