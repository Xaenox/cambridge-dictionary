package auth

import firebase.FirebaseFirestoreDataSource
import notifications.FCMTokenManager

class UserTokenManager(
    private val fcmTokenManager: FCMTokenManager,
    private val firestoreDataSource: FirebaseFirestoreDataSource
) {
    suspend fun updateUserToken(userId: String) {
        try {
            fcmTokenManager.getToken()?.let { token ->
                firestoreDataSource.updateUserFcmToken(userId, token)
            }
        } catch (e: Exception) {
            // Handle error appropriately
        }
    }
}
