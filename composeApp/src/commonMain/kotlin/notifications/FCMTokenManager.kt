package notifications

interface FCMTokenManager {
    suspend fun getToken(): String?
    suspend fun deleteToken()
}
