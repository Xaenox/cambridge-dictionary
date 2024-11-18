package notifications

class FCMTokenManagerImpl : FCMTokenManager {
    override suspend fun getToken(): String? {
        // iOS implementation would go here
        // For now return null since iOS push notifications aren't implemented yet
        return null
    }

    override suspend fun deleteToken() {
        // iOS implementation would go here
    }
}
