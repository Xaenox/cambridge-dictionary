package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import utils.OnOutput
import utils.componentScope

interface AuthComponent {

    val state: Value<AuthState>

    fun onLoginChanged(value: String)
    fun onPasswordChanged(value: String)
    fun onTermsAccepted(value: Boolean)
    fun onPasswordReset()
    fun onLoginClicked()
    fun onSignInClicked()
    fun onSignUpClicked()
    fun onGoogleAuthClicked()
    fun onAppleAuthClicked()

    sealed interface Output {
        data object OnBackPressed : Output

        data object OnLoginFinished : Output
    }
}

class DefaultAuthComponent(
    componentContext: ComponentContext,
    private val authRepository: AuthRepository,
    private val googleAuthUiProvider: GoogleAuthUiProvider,
    private val onOutput: OnOutput<AuthComponent.Output>
) : AuthComponent, ComponentContext by componentContext {

    override val state: MutableValue<AuthState> = MutableValue(AuthState.emptyState())

    override fun onLoginClicked() {
        val currentState = state.value
        if (currentState.isSignIn) {
            componentScope.launch(Dispatchers.IO) {
                authRepository.signInWithLoginPassword(currentState.login, currentState.password)
            }
        } else {
            componentScope.launch(Dispatchers.IO) {
                authRepository.signUpWithLoginPassword(currentState.login, currentState.password)
            }
        }
    }

    override fun onSignInClicked() {
        state.value = state.value.copy(isSignIn = true)
    }

    override fun onSignUpClicked() {
        state.value = state.value.copy(isSignIn = false)
    }

    override fun onPasswordReset() {
        componentScope.launch(Dispatchers.IO) {
            authRepository.passwordReset(state.value.login)
        }
    }

    override fun onAppleAuthClicked() {
        componentScope.launch {
            authRepository.signInWithApple()
        }
    }

    override fun onGoogleAuthClicked() {
        componentScope.launch(Dispatchers.IO) {
            val googleSignInData = googleAuthUiProvider.signIn()
            googleSignInData?.let { authRepository.signInWithGoogle(it.idToken, null) }
        }
    }

    override fun onLoginChanged(value: String) {
        state.value = state.value.copy(login = value)
    }

    override fun onPasswordChanged(value: String) {
        state.value = state.value.copy(password = value)
    }

    override fun onTermsAccepted(value: Boolean) {
        state.value = state.value.copy(isTermsAccepted = value)
    }
}

data class AuthState(
    val login: String,
    val password: String,
    val isTermsAccepted: Boolean,
    val isAvailableToLogin: Boolean,
    val isSignIn: Boolean
) {
    companion object {
        fun emptyState() = AuthState("", "", false, false, true)
    }
}package auth

import com.arkivanov.decompose.value.Value

interface AuthComponent {
    val state: Value<State>
    
    fun onLoginChanged(value: String)
    fun onPasswordChanged(value: String)
    fun onLoginClicked()
    fun onGoogleAuthClicked()
    fun onAppleAuthClicked() 
    fun onSignUpClicked()
    fun onSignInClicked()

    data class State(
        val login: String = "",
        val password: String = "",
        val isSignIn: Boolean = true,
        val loginError: String? = null,
        val passwordError: String? = null,
        val isFormValid: Boolean = false
    )
}
