package notifications

import platform.Foundation.NSUUID
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import utils.Logger

class NotificationManagerImpl : NotificationManager {

    private companion object {
        const val TAG = "NotificationManagerImpl"
        const val IDENTIFIER_WORD_OF_THE_DAY = "word_of_the_day"
        const val IDENTIFIER_NEW_FEATURE = "new_feature"
        const val IDENTIFIER_WEEKLY_DIGEST = "weekly_digest"
    }

    private val notificationCenter = UNUserNotificationCenter.currentNotificationCenter()

    override fun showWordOfTheDayNotification(word: String, definition: String) {
        showNotification(
            title = "Word of the Day: $word",
            body = definition,
            identifier = IDENTIFIER_WORD_OF_THE_DAY
        )
    }

    override fun showNewFeatureNotification(title: String, content: String) {
        showNotification(
            title = title,
            body = content,
            identifier = IDENTIFIER_NEW_FEATURE
        )
    }

    override fun showWeeklyDigestNotification(title: String, content: String) {
        showNotification(
            title = title,
            body = content,
            identifier = IDENTIFIER_WEEKLY_DIGEST
        )
    }

    private fun showNotification(title: String, body: String, identifier: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound())
        }

        val uniqueId = "${identifier}_${NSUUID().UUIDString()}"
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = uniqueId,
            content = content,
            trigger = null
        )

        notificationCenter.addNotificationRequest(request) { error ->
            if (error != null) {
                Logger.e(
                    "Failed to show notification '$identifier': ${error.localizedDescription}",
                    tag = TAG
                )
            } else {
                Logger.d("Notification '$identifier' scheduled successfully", tag = TAG)
            }
        }
    }
}
