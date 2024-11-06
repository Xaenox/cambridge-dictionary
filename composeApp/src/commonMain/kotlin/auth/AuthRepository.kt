package auth

import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import firebase.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock
import notifications.FCMTokenManager
import purchases.RevenueCatRepository

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val firebaseFirestoreDataSource: FirebaseFirestoreDataSource,
    private val revenueCatRepository: RevenueCatRepository,
    private val fcmTokenManager: FCMTokenManager,
    ) {
    val userState = MutableStateFlow(firebaseAuthDataSource.getUser().convertToUserState())

    suspend fun signInWithGoogle(idToken: String, accessToken: String?) {
        firebaseAuthDataSource.signInWithGoogle(idToken, accessToken)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithApple() {
        firebaseAuthDataSource.signInWithApple()
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signInWithLoginPassword(email, password)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signUpWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signUpWithLoginPassword(email, password)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun passwordReset(email: String) {
        firebaseAuthDataSource.resetPassword(email)
    }

    suspend fun logout() {
        firebaseAuthDataSource.logout()
        revenueCatRepository.logout()
        updateUserState()
    }

    suspend fun deleteAccount() {
        firebaseAuthDataSource.deleteMe()
        revenueCatRepository.reset()
        updateUserState()
    }

    suspend fun updateUserFcmToken(userId: String, token: String) {
        val tokenData = mapOf(
            "fcmToken" to token,
            "tokenUpdatedAt" to Clock.System.now().toEpochMilliseconds()
        )
        
        try {
            firebaseFirestoreDataSource.update(USERS_COLLECTION, userId, tokenData)
        } catch (e: Exception) {
            firebaseFirestoreDataSource.add(USERS_COLLECTION, userId, tokenData)
        }
    }

    private suspend fun handleSuccessfulAuth(
        user: User
    ) {
        userState.value = UserState.LoggedIn(user)
        if (!hasUser(user)) {
            addUserToFirestore(user)
        }
        revenueCatRepository.identify(user.id)
        updateUserToken(user.id)
    }

    private suspend fun hasUser(user: User): Boolean = firebaseFirestoreDataSource.exists(USERS_COLLECTION, user.id)

    private suspend fun addUserToFirestore(user: User) {
        firebaseFirestoreDataSource.add(
            collection = USERS_COLLECTION,
            document = user.id,
            data = mapOf(
                "name" to user.name,
                "email" to user.email
            )
        )
    }

    private fun updateUserState() {
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()
    }

    private suspend fun updateUserToken(userId: String) {
        try {
            fcmTokenManager.getToken()?.let { token ->
                updateUserFcmToken(userId, token)
            }
        } catch (e: Exception) {
            // Handle error appropriately
        }
    }

    private fun User?.convertToUserState(): UserState = this?.let {
        UserState.LoggedIn(it)
    } ?: UserState.LoggedOut

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}

sealed interface UserState {
    data object LoggedOut : UserState
    data class LoggedIn(val user: User) : UserState
}
