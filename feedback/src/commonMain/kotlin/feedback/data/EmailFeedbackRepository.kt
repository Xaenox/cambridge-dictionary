package feedback.data

import feedback.domain.Feedback
import feedback.domain.FeedbackRepository

class EmailFeedbackRepository(
    private val emailSender: EmailSender,
    private val emailFeedbackConfig: EmailFeedbackConfig
) : FeedbackRepository {

    override suspend fun sendFeedback(feedback: Feedback) {
        val targetEmail = emailFeedbackConfig.feedbackEmail
        val subject = emailFeedbackConfig.subject
        val body = buildString {
            appendLine("Message: ${feedback.message}")
            if (!feedback.contactEmail.isNullOrBlank()) {
                appendLine("Contact Email: ${feedback.contactEmail}")
            }
            if (feedback.metadata.isNotEmpty()) {
                appendLine("\nMetadata:")
                feedback.metadata.forEach { (key, value) ->
                    appendLine("$key: $value")
                }
            }
        }

        emailSender.sendEmail(
            toEmail = targetEmail,
            subject = subject,
            body = body
        )
    }
}
