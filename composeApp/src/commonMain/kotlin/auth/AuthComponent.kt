package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.TextField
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
        val login: TextField = TextField(text = "", label = "Email", minLength = 1),
        val password: TextField = TextField(text = "", label = "Password", minLength = 6),
        val isSignIn: Boolean = true,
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
                authRepository.signInWithLoginPassword(currentState.login.text, currentState.password.text)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            }
        } else {
            componentScope.safeLaunch(Dispatchers.IO) {
                authRepository.signUpWithLoginPassword(currentState.login.text, currentState.password.text)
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
        val error = when {
            value.isEmpty() -> "Email cannot be empty"
            !value.contains("@") -> "Invalid email format"
            else -> null
        }
        
        state.value = state.value.copy(
            login = state.value.login.copy(
                text = value,
                error = error
            ),
            isFormValid = isFormValid()
        )
    }

    override fun onPasswordChanged(value: String) {
        val error = when {
            value.isEmpty() -> "Password cannot be empty"
            value.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        
        state.value = state.value.copy(
            password = state.value.password.copy(
                text = value,
                error = error
            ),
            isFormValid = isFormValid()
        )
    }

    override fun onCloseClicked() {
        onOutput(AuthComponent.Output.OnBackPressed)
    }

    private fun isFormValid(): Boolean {
        return state.value.login.isValid && state.value.password.isValid
    }
}
