package notifications

interface NotificationTopicManager {
    suspend fun subscribeToTopic(topic: String)
    suspend fun unsubscribeFromTopic(topic: String)

    companion object {
        const val TOPIC_WORD_OF_THE_DAY = "word_of_the_day"
        const val TOPIC_NEW_FEATURES = "new_features"
        const val TOPIC_WEEKLY_DIGEST = "weekly_digest"
    }
}
