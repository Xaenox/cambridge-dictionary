package word.api

import kotlinx.serialization.Serializable

@Serializable
data class WordDetailsRequest(
    val word: String,
    val lang: String
)