package notifications

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import settings.NotificationPreferences

class NotificationTopicManagerImpl(
    private val notificationPrefs: NotificationPreferences
) : NotificationTopicManager {
    override suspend fun subscribeToTopic(topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
    }

    override suspend fun updateTopicsState() {
        if (notificationPrefs.wordOfTheWeekEnabled) {
            subscribeToTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        } else {
            unsubscribeFromTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        }
        if (notificationPrefs.newFeaturesEnabled) {
            subscribeToTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
        } else {
            unsubscribeFromTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
        }
    }
}
