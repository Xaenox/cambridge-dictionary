package feedback.domain

interface FeedbackRepository {
    suspend fun sendFeedback(feedback: Feedback)
}
