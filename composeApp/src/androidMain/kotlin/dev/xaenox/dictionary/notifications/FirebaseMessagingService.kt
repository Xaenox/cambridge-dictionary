package dev.xaenox.dictionary.notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import firebase.FirebaseFirestoreDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import notifications.NotificationManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DictionaryFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {
    private val notificationManager: NotificationManager by inject()
    private val firestoreDataSource: FirebaseFirestoreDataSource by inject()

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
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FirebaseAuth.getInstance().currentUser?.uid?.let { userId ->
                    firestoreDataSource.updateUserFcmToken(userId, token)
                }
            } catch (e: Exception) {
                // Handle error appropriately
            }
        }
    }
}
