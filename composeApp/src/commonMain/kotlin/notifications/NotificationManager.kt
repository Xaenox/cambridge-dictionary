package notifications

interface NotificationManager {
    fun showWordOfTheDayNotification(word: String, definition: String)
    fun showNewFeatureNotification(title: String, content: String)
    fun showWeeklyDigestNotification(title: String, content: String)
}
