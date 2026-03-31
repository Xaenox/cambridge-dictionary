package notifications

import utils.Logger

class NotificationTopicManagerImpl : NotificationTopicManager {

    private companion object {
        const val TAG = "NotificationTopicManagerImpl"
    }

    override suspend fun subscribeToTopic(topic: String) {
        Logger.w("subscribeToTopic('$topic') not yet implemented for iOS", tag = TAG)
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        Logger.w("unsubscribeFromTopic('$topic') not yet implemented for iOS", tag = TAG)
    }

    override suspend fun updateTopicsState() {
        Logger.w("updateTopicsState() not yet implemented for iOS", tag = TAG)
    }
}
