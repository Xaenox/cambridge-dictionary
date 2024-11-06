package auth

import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import firebase.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock
import purchases.RevenueCatRepository

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val firebaseFirestoreDataSource: FirebaseFirestoreDataSource,
    private val revenueCatRepository: RevenueCatRepository,
    private val userTokenManager: UserTokenManager
) {

    val userState = MutableStateFlow(firebaseAuthDataSource.getUser().convertToUserState())

    suspend fun signInWithGoogle(idToken: String, accessToken: String?) {
        firebaseAuthDataSource.signInWithGoogle(idToken, accessToken).getOrNull()?.let {
            userState.value = it.convertToUserState()
            it.addToFirestore()
            revenueCatRepository.identify(it.id)
            userTokenManager.updateUserToken(it.id)
        }
    }

    suspend fun signInWithApple() {
        error("Add apple implementation")
        firebaseAuthDataSource.signInWithApple().getOrNull()?.let {
            userState.value = it.convertToUserState()
            it.addToFirestore()
        }
    }

    suspend fun signInWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signInWithLoginPassword(email, password).getOrNull()?.let {
            userState.value = UserState.LoggedIn(it)
            revenueCatRepository.identify(it.id)
            userTokenManager.updateUserToken(it.id)
        }
    }

    suspend fun signUpWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signUpWithLoginPassword(email, password).getOrNull()?.let {
            userState.value = it.convertToUserState()
            it.addToFirestore()
        }
    }

    suspend fun passwordReset(email: String) {
        firebaseAuthDataSource.resetPassword(email)
    }

    suspend fun logout() {
        firebaseAuthDataSource.logout()
        revenueCatRepository.logout()
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()
    }

    suspend fun deleteAccount() {
        // Required by https://support.google.com/googleplay/android-developer/answer/10144311?sjid=15305664772907419722-EU&visit_id=638626143770061855-2015760141&rd=1#account_deletion
        firebaseAuthDataSource.deleteMe()
        revenueCatRepository.reset()
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()
    }

    suspend fun updateUserFcmToken(userId: String, token: String) {
        try {
            firebaseFirestoreDataSource.update(
                collection = "users",
                document = userId,
                data = mapOf(
                    "fcmToken" to token,
                    "tokenUpdatedAt" to Clock.System.now().toEpochMilliseconds()
                )
            )
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firebaseFirestoreDataSource.add(
                collection = "users",
                document = userId,
                data = mapOf(
                    "fcmToken" to token,
                    "tokenUpdatedAt" to Clock.System.now().toEpochMilliseconds()
                )
            )
        }
    }

    private suspend fun User.addToFirestore() {
        firebaseFirestoreDataSource.add("users", id, mapOf("name" to name, "email" to email))
    }

    private fun User?.convertToUserState(): UserState = this?.let {
        UserState.LoggedIn(it)
    } ?: UserState.LoggedOut

}

sealed interface UserState {
    data object LoggedOut : UserState
    data class LoggedIn(val user: User) : UserState
}
