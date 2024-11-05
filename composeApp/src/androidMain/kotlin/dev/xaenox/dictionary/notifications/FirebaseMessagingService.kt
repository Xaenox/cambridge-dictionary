package dev.xaenox.dictionary.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import notifications.NotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DictionaryFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {
    private val notificationManager: NotificationManager by inject()

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        message.data.let { data ->
            when (data["type"]) {
                "word_of_the_day" -> {
                    notificationManager.showWordOfTheDayNotification(
                        data["word"] ?: "",
                        data["definition"] ?: ""
                    )
                }
                "new_feature" -> {
                    notificationManager.showNewFeatureNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
                "weekly_digest" -> {
                    notificationManager.showWeeklyDigestNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Here you should send the token to your server
    }
}
package dev.xaenox.dictionary.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import notifications.NotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DictionaryFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {
    private val notificationManager: NotificationManager by inject()

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        message.data.let { data ->
            when (data["type"]) {
                "word_of_the_day" -> {
                    notificationManager.showWordOfTheDayNotification(
                        data["word"] ?: "",
                        data["definition"] ?: ""
                    )
                }
                "new_feature" -> {
                    notificationManager.showNewFeatureNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
                "weekly_digest" -> {
                    notificationManager.showWeeklyDigestNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Here you should send the token to your server
    }
}
package dev.xaenox.dictionary.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import notifications.NotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DictionaryFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {
    private val notificationManager: NotificationManager by inject()

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        message.data.let { data ->
            when (data["type"]) {
                "word_of_the_day" -> {
                    notificationManager.showWordOfTheDayNotification(
                        data["word"] ?: "",
                        data["definition"] ?: ""
                    )
                }
                "new_feature" -> {
                    notificationManager.showNewFeatureNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
                "weekly_digest" -> {
                    notificationManager.showWeeklyDigestNotification(
                        data["title"] ?: "",
                        data["content"] ?: ""
                    )
                }
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Here you should send the token to your server
    }
}
