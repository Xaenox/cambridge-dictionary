package feedback.domain

import feedback.data.AppInfoProvider
import feedback.data.UserIdProvider
import feedback.domain.exception.FeedbackException
import kotlinx.coroutines.CancellationException

class SendFeedbackUseCase(
    private val repository: FeedbackRepository,
    private val userIdProvider: UserIdProvider,
    private val appInfoProvider: AppInfoProvider,
) {
    suspend operator fun invoke(message: String, email: String?) {
        val userId = getUserId()
        val appInfo = appInfoProvider.provide()

        val feedback = Feedback(
            message = message,
            contactEmail = email?.takeIf { it.isNotBlank() },
            metadata = buildMetadata(userId, appInfo)
        )
        repository.sendFeedback(feedback)
    }

    private fun buildMetadata(userId: String?, appInfo: Map<String, String>): Map<String, String> {
        return buildMap {
            userId?.let { put("User ID", it) }
            putAll(appInfo)
        }
    }

    private suspend fun getUserId(): String? {
        return try {
            userIdProvider.provide()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw FeedbackException.ProviderUnavailable("Cannot get user ID: ${e.message}", e)
        }
    }
}
