package notifications

import auth.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import error.domain.ErrorHandler
import error.domain.UnAuthorizedError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import utils.safeLaunch

class DictionaryFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {
    private val notificationManager: NotificationManager by inject()
    private val authRepository: AuthRepository by inject()
    private val errorHandler: ErrorHandler by lazy { get() }
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

    override fun onDestroy() {
        coroutineScope.cancel()
        super.onDestroy()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        coroutineScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            FirebaseAuth.getInstance().currentUser?.uid?.let { userId ->
                authRepository.updateUserFcmToken(userId, token)
            } ?: throw UnAuthorizedError("Current User in firebaseAuth is null")
        }
    }
}
