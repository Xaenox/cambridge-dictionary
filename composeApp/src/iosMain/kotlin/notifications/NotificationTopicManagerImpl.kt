package notifications

class NotificationTopicManagerImpl : NotificationTopicManager {
    override suspend fun subscribeToTopic(topic: String) {
        // iOS implementation would go here
        // For now this is a no-op since we haven't implemented iOS push notifications
        TODO("Not yet implemented")
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        // iOS implementation would go here
        // For now this is a no-op since we haven't implemented iOS push notifications
        TODO("Not yet implemented")
    }

    override suspend fun updateTopicsState() {
        TODO("Not yet implemented")
    }
}
