package notifications

class FCMTokenManagerImpl : FCMTokenManager {
    override suspend fun getToken(): String {
        // iOS implementation would go here
        // For now return null since iOS push notifications aren't implemented yet
        throw IllegalStateException("iOS push notifications aren't implemented yet")
    }

    override suspend fun deleteToken() {
        throw IllegalStateException("iOS push notifications aren't implemented yet")
    }
}
