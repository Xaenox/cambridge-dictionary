package auth

import firebase.User
import kotlinx.coroutines.flow.MutableStateFlow

class AuthRepository {

    val userState = MutableStateFlow<UserState>(UserState.LoggedOut)


}

sealed interface UserState {
    data object LoggedOut : UserState
    data class LoggedIn(val user: User) : UserState
}