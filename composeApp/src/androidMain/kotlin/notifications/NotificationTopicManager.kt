package notifications

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class NotificationTopicManager {
    suspend fun subscribeToTopic(topic: String) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun unsubscribeFromTopic(topic: String) {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    companion object {
        const val TOPIC_WORD_OF_THE_DAY = "word_of_the_day"
        const val TOPIC_NEW_FEATURES = "new_features"
        const val TOPIC_WEEKLY_DIGEST = "weekly_digest"
    }
}
