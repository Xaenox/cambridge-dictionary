package auth

import notifications.FCMTokenManager

class UserTokenManager(
    private val fcmTokenManager: FCMTokenManager,
    private val authRepository: AuthRepository
) {
    suspend fun updateUserToken(userId: String) {
        try {
            fcmTokenManager.getToken()?.let { token ->
                authRepository.updateUserFcmToken(userId, token)
            }
        } catch (e: Exception) {
            // Handle error appropriately
        }
    }
}
