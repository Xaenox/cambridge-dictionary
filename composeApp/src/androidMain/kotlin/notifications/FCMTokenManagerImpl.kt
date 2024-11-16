package notifications

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class FCMTokenManagerImpl : FCMTokenManager {
    override suspend fun getToken(): String {
        return FirebaseMessaging.getInstance().token.await()
    }

    override suspend fun deleteToken() {
        FirebaseMessaging.getInstance().deleteToken().await()
    }
}
