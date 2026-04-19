package feedback.domain

import kotlinx.serialization.Serializable

@Serializable
data class Feedback(
    val message: String,
    val contactEmail: String? = null,
    val metadata: Map<String, String> = emptyMap()
)
