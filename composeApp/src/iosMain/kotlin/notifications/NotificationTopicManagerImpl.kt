package notifications

import bridges.FirebaseMessagingBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import settings.NotificationPreferences
import utils.Logger
import kotlin.coroutines.resume

class NotificationTopicManagerImpl(
    private val notificationPrefs: NotificationPreferences
) : NotificationTopicManager, KoinComponent {
    private val bridge: FirebaseMessagingBridge by inject()
    private val TAG = "NotificationTopicManager.iOS"

    override suspend fun subscribeToTopic(topic: String) {
        suspendCancellableCoroutine { cont ->
            bridge.subscribeToTopic(topic) { error ->
                if (error != null) Logger.e(tag = TAG, message = "Subscribe $topic failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        suspendCancellableCoroutine { cont ->
            bridge.unsubscribeFromTopic(topic) { error ->
                if (error != null) Logger.e(tag = TAG, message = "Unsubscribe $topic failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    override suspend fun updateTopicsState() {
        if (notificationPrefs.wordOfTheWeekEnabled) subscribeToTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        else unsubscribeFromTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        if (notificationPrefs.newFeaturesEnabled) subscribeToTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
        else unsubscribeFromTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
    }
}
