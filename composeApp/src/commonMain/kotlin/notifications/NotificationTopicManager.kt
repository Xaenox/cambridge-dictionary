package notifications

import kotlinx.serialization.Serializable

interface NotificationTopicManager {
    suspend fun subscribeToTopic(topic: String)
    suspend fun unsubscribeFromTopic(topic: String)
    suspend fun updateTopicsState()
}


@Serializable
data class NotificationTopic(
    val id: String,
    val title: String,
    val description: String,
)

data object NotificationTopicProvider {

    const val TOPIC_WORD_OF_THE_WEEK = "word_of_the_week"
    const val TOPIC_NEW_FEATURES = "new_features"
    const val TOPIC_WEEKLY_DIGEST = "weekly_digest"


    val topics: List<NotificationTopic> = listOf(
        NotificationTopic(
            id = TOPIC_WORD_OF_THE_WEEK,
            title = "Word of the Week",
            description = "Weekly notifications for new words"
        ),
        NotificationTopic(
            id = TOPIC_NEW_FEATURES,
            title = "New Features",
            description = "Updates about new app features"
        ),
//        NotificationTopic(
//            id = TOPIC_WEEKLY_DIGEST,
//            title = "Weekly Digest",
//            description = "Weekly summary of your learning progress"
//        )
    )
}