package notifications

import bridges.FirebaseMessagingBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger
import kotlin.coroutines.resume

class FCMTokenManagerImpl : FCMTokenManager, KoinComponent {
    private val bridge: FirebaseMessagingBridge by inject()
    private val TAG = "FCMTokenManager.iOS"
    private var cachedToken: String? = null

    override suspend fun getToken(): String = suspendCancellableCoroutine { cont ->
        bridge.getToken { token, error ->
            if (error != null) {
                Logger.e(tag = TAG, message = "Failed to get token: ${error.localizedDescription}")
                cont.resume(cachedToken ?: "")
            } else {
                cachedToken = token ?: ""
                cont.resume(cachedToken!!)
            }
        }
    }

    override suspend fun deleteToken() {
        suspendCancellableCoroutine { cont ->
            bridge.deleteToken { error ->
                if (error != null) Logger.e(tag = TAG, message = "Failed to delete token: ${error.localizedDescription}")
                cachedToken = null
                cont.resume(Unit)
            }
        }
    }

    override suspend fun saveTokenLocally(token: String) { cachedToken = token }
    override suspend fun getCachedToken(): String? = cachedToken
}
