package home

import kotlinx.serialization.Serializable

@Serializable
data class DailyQuiz(
    val question: String,
    val answers: List<String>,
) {
    companion object {
        fun emptyQuiz() = DailyQuiz("", emptyList())
    }
}