package notifications

import cocoapods.FirebaseMessaging.FIRMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import utils.Logger
import kotlin.coroutines.resume

class FCMTokenManagerImpl : FCMTokenManager {
    private val TAG = "FCMTokenManager.iOS"
    private var cachedToken: String? = null

    override suspend fun getToken(): String = suspendCancellableCoroutine { continuation ->
        FIRMessaging.messaging().tokenWithCompletion { token, error ->
            if (error != null) {
                Logger.e("Failed to get FCM token: ${error.localizedDescription}", tag = TAG)
                continuation.resume(cachedToken ?: "")
            } else {
                val tokenValue = token ?: ""
                cachedToken = tokenValue
                continuation.resume(tokenValue)
            }
        }
    }

    override suspend fun deleteToken() {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().deleteTokenWithCompletion { error ->
                if (error != null) {
                    Logger.e("Failed to delete FCM token: ${error.localizedDescription}", tag = TAG)
                }
                cachedToken = null
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun saveTokenLocally(token: String) {
        cachedToken = token
    }

    override suspend fun getCachedToken(): String? {
        return cachedToken
    }
}
