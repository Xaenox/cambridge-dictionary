package notifications

interface FCMTokenManager {
    /**
     * Get fresh FCM token from Firebase
     */
    suspend fun getToken(): String

    /**
     * Delete FCM token from Firebase and local cache
     */
    suspend fun deleteToken()

    /**
     * Save FCM token to local cache (DataStore)
     */
    suspend fun saveTokenLocally(token: String)

    /**
     * Get cached FCM token from local storage
     * Returns null if no token is cached
     */
    suspend fun getCachedToken(): String?
}
