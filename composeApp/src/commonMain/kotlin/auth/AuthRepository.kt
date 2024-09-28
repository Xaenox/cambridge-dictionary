package auth

import firebase.FirebaseAuthDataSource
import firebase.User
import kotlinx.coroutines.flow.MutableStateFlow

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource
) {

    val userState =
        MutableStateFlow<UserState>(firebaseAuthDataSource.getUser().convertToUserState())

    suspend fun signInWithGoogle(idToken: String, accessToken: String?) {
        userState.value = firebaseAuthDataSource.signInWithGoogle(idToken, accessToken).getOrNull()
            .convertToUserState()
    }

    suspend fun signInWithApple() {
        error("Add apple implementation")
        userState.value = firebaseAuthDataSource.signInWithApple().getOrNull().convertToUserState()
    }

    suspend fun signInWithLoginPassword(email: String, password: String) {
        userState.value =
            firebaseAuthDataSource.signInWithLoginPassword(email, password).getOrNull()
                .convertToUserState()
    }

    suspend fun signUpWithLoginPassword(email: String, password: String) {
        userState.value =
            firebaseAuthDataSource.signUpWithLoginPassword(email, password).getOrNull()
                .convertToUserState()
    }

    suspend fun passwordReset(email: String) {
        firebaseAuthDataSource.resetPassword(email)
    }

    suspend fun logout() {
        firebaseAuthDataSource.logout()
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()
    }

    suspend fun deleteAccount() {
        // Required by https://support.google.com/googleplay/android-developer/answer/10144311?sjid=15305664772907419722-EU&visit_id=638626143770061855-2015760141&rd=1#account_deletion
        firebaseAuthDataSource.deleteMe()
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()
    }

    private fun User?.convertToUserState(): UserState = this?.let {
        UserState.LoggedIn(it)
    } ?: UserState.LoggedOut

}

sealed interface UserState {
    data object LoggedOut : UserState
    data class LoggedIn(val user: User) : UserState
}