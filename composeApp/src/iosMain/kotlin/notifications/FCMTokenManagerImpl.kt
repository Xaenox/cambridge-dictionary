package notifications

import io.github.aakira.napier.Napier

/**
 * iOS implementation of FCMTokenManager.
 * Returns empty token as push notifications are not yet implemented.
 * This prevents crashes in AuthRepository when it calls getToken().
 */
class FCMTokenManagerImpl : FCMTokenManager {
    override suspend fun getToken(): String {
        Napier.w("iOS push notifications not implemented, returning empty token")
        return "" // Возвращаем пустую строку вместо исключения
    }

    override suspend fun deleteToken() {
        Napier.w("iOS push notifications not implemented, deleteToken is no-op")
        // No-op
    }

    override suspend fun saveTokenLocally(token: String) {
        Napier.w("iOS push notifications not implemented, saveTokenLocally is no-op")
        // No-op for iOS
    }

    override suspend fun getCachedToken(): String? {
        Napier.w("iOS push notifications not implemented, getCachedToken returns null")
        return null // No cached token on iOS
    }
}
