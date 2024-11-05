package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface AuthComponent {
    val state: Value<State>
    
    fun onLoginChanged(value: String)
    fun onPasswordChanged(value: String)
    fun onLoginClicked()
    fun onGoogleAuthClicked()
    fun onAppleAuthClicked() 
    fun onSignUpClicked()
    fun onSignInClicked()
    fun onCloseClicked()

    data class State(
        val login: String = "",
        val password: String = "",
        val isSignIn: Boolean = true,
        val loginError: String? = null,
        val passwordError: String? = null,
        val isFormValid: Boolean = false
    )

    sealed interface Output {
        object OnBackPressed : Output
        object OnLoginFinished : Output
    }
}

class DefaultAuthComponent(
    componentContext: ComponentContext,
    private val authRepository: AuthRepository,
    private val googleAuthUiProvider: GoogleAuthUiProvider,
    private val onOutput: OnOutput<AuthComponent.Output>
) : AuthComponent, ComponentContext by componentContext {

    override val state: MutableValue<AuthComponent.State> = MutableValue(AuthComponent.State())

    override fun onLoginClicked() {
        val currentState = state.value
        if (currentState.isSignIn) {
            componentScope.safeLaunch(Dispatchers.IO) {
                authRepository.signInWithLoginPassword(currentState.login, currentState.password)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            }
        } else {
            componentScope.safeLaunch(Dispatchers.IO) {
                authRepository.signUpWithLoginPassword(currentState.login, currentState.password)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            }
        }
    }

    override fun onSignInClicked() {
        state.value = state.value.copy(isSignIn = true)
    }

    override fun onSignUpClicked() {
        state.value = state.value.copy(isSignIn = false)
    }

    override fun onAppleAuthClicked() {
        componentScope.safeLaunch {
            authRepository.signInWithApple()
            withContext(Dispatchers.Main) {
                onOutput(AuthComponent.Output.OnLoginFinished)
            }
        }
    }

    override fun onGoogleAuthClicked() {
        componentScope.safeLaunch(Dispatchers.IO) {
            val googleSignInData = googleAuthUiProvider.signIn()
            googleSignInData?.let { 
                authRepository.signInWithGoogle(it.idToken, null)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            }
        }
    }

    override fun onLoginChanged(value: String) {
        state.value = state.value.copy(
            login = value,
            loginError = validateEmail(value),
            isFormValid = isFormValid(value, state.value.password)
        )
    }

    override fun onPasswordChanged(value: String) {
        state.value = state.value.copy(
            password = value,
            passwordError = validatePassword(value),
            isFormValid = isFormValid(state.value.login, value)
        )
    }

    override fun onCloseClicked() {
        onOutput(AuthComponent.Output.OnBackPressed)
    }

    private fun validateEmail(email: String): String? {
        return when {
            email.isEmpty() -> "Email cannot be empty"
            !email.contains("@") -> "Invalid email format"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password cannot be empty"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    private fun isFormValid(email: String, password: String): Boolean {
        return validateEmail(email) == null && validatePassword(password) == null
    }
}
