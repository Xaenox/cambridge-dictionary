package notifications

import cocoapods.FirebaseMessaging.FIRMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import settings.NotificationPreferences
import utils.Logger
import kotlin.coroutines.resume

class NotificationTopicManagerImpl(
    private val notificationPrefs: NotificationPreferences
) : NotificationTopicManager {
    private val TAG = "NotificationTopicManager.iOS"

    override suspend fun subscribeToTopic(topic: String) {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().subscribeToTopic(topic) { error ->
                if (error != null) {
                    Logger.e("Subscribe to $topic failed: ${error.localizedDescription}", tag = TAG)
                }
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().unsubscribeFromTopic(topic) { error ->
                if (error != null) {
                    Logger.e("Unsubscribe from $topic failed: ${error.localizedDescription}", tag = TAG)
                }
                continuation.resume(Unit)
            }
        }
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
