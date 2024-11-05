package settings

import com.russhwolf.settings.Settings
import notifications.NotificationTopicManager.Companion.TOPIC_NEW_FEATURES
import notifications.NotificationTopicManager.Companion.TOPIC_WEEKLY_DIGEST
import notifications.NotificationTopicManager.Companion.TOPIC_WORD_OF_THE_DAY

class NotificationPreferences(private val settings: Settings) {
    var wordOfTheDayEnabled: Boolean
        get() = settings.getBoolean(PREF_WORD_OF_THE_DAY, true)
        set(value) = settings.putBoolean(PREF_WORD_OF_THE_DAY, value)

    var newFeaturesEnabled: Boolean
        get() = settings.getBoolean(PREF_NEW_FEATURES, true)
        set(value) = settings.putBoolean(PREF_NEW_FEATURES, value)

    var weeklyDigestEnabled: Boolean
        get() = settings.getBoolean(PREF_WEEKLY_DIGEST, true)
        set(value) = settings.putBoolean(PREF_WEEKLY_DIGEST, value)

    companion object {
        private const val PREF_WORD_OF_THE_DAY = "notifications_word_of_the_day"
        private const val PREF_NEW_FEATURES = "notifications_new_features"
        private const val PREF_WEEKLY_DIGEST = "notifications_weekly_digest"
    }
}
