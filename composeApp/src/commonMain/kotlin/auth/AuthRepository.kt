package auth

import firebase.FirebaseAuthDataSource
import firebase.User
import kotlinx.coroutines.flow.MutableStateFlow

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource
) {

    val userState =
        MutableStateFlow<UserState>(firebaseAuthDataSource.getUser().convertToUserState())

    suspend fun signInWithGoogle(idToken: String, accessToken: String) {
        userState.value = firebaseAuthDataSource.signInWithGoogle(idToken, accessToken).getOrNull()
            .convertToUserState()
    }

    suspend fun signInWithApple() {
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

    suspend fun logout() {
        firebaseAuthDataSource.logout()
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