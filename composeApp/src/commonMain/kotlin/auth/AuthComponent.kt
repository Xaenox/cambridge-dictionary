package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.Button
import components.TextField
import components.safeLaunchWithLoading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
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
        val isFormValid: Boolean = false,
        val mainButton: Button = Button(text = "Sign In"),
        val googleButton: Button = Button(text = "Continue with Google"),
        val appleButton: Button = Button(text = "Continue with Apple")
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

    private val _state = MutableValue(AuthComponent.State())
    override val state: Value<AuthComponent.State> = _state
    
    private val mainButtonState = MutableStateFlow(_state.value.mainButton)
    private val googleButtonState = MutableStateFlow(_state.value.googleButton) 
    private val appleButtonState = MutableStateFlow(_state.value.appleButton)

    init {
        componentScope.launch {
            mainButtonState.collect { button ->
                _state.value = _state.value.copy(mainButton = button)
            }
        }
        componentScope.launch {
            googleButtonState.collect { button ->
                _state.value = _state.value.copy(googleButton = button)
            }
        }
        componentScope.launch {
            appleButtonState.collect { button ->
                _state.value = _state.value.copy(appleButton = button)
            }
        }
    }

    override fun onLoginClicked() {
        val currentState = state.value
        componentScope.safeLaunchWithLoading(mainButtonState) {
            if (currentState.isSignIn) {
                authRepository.signInWithLoginPassword(currentState.login.text, currentState.password.text)
            } else {
                authRepository.signUpWithLoginPassword(currentState.login.text, currentState.password.text)
            }
            withContext(Dispatchers.Main) {
                onOutput(AuthComponent.Output.OnLoginFinished)
            }
        }
    }

    override fun onSignInClicked() {
        _state.value = _state.value.copy(
            isSignIn = true
        )
        componentScope.launch {
            mainButtonState.emit(
                mainButtonState.value.copy(
                    text = "Sign In",
                    isEnabled = _state.value.isFormValid
                )
            )
        }
    }

    override fun onSignUpClicked() {
        _state.value = _state.value.copy(
            isSignIn = false
        )
        componentScope.launch {
            mainButtonState.emit(
                mainButtonState.value.copy(
                    text = "Sign Up",
                    isEnabled = _state.value.isFormValid
                )
            )
        }
    }

    override fun onAppleAuthClicked() {
        componentScope.safeLaunchWithLoading(appleButtonState) {
            authRepository.signInWithApple()
            withContext(Dispatchers.Main) {
                onOutput(AuthComponent.Output.OnLoginFinished)
            }
        }
    }

    override fun onGoogleAuthClicked() {
        componentScope.safeLaunchWithLoading(googleButtonState) {
            val googleSignInData = googleAuthUiProvider.signIn()
            googleSignInData?.let {
                authRepository.signInWithGoogle(it.idToken, null)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            }
        }
    }

    private fun updateMainButtonState() {
        componentScope.launch {
            mainButtonState.emit(
                mainButtonState.value.copy(
                    isEnabled = _state.value.isFormValid
                )
            )
        }
    }

    override fun onLoginChanged(value: String) {
        val error = when {
            value.isEmpty() -> "Email cannot be empty"
            !value.contains("@") -> "Invalid email format"
            else -> null
        }
        
        _state.value = _state.value.copy(
            login = _state.value.login.copy(
                text = value,
                error = error
            )
        )
        
        _state.value = _state.value.copy(isFormValid = isFormValid())
        updateMainButtonState()
    }

    override fun onPasswordChanged(value: String) {
        val error = when {
            value.isEmpty() -> "Password cannot be empty"
            value.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        
        _state.value = _state.value.copy(
            password = _state.value.password.copy(
                text = value,
                error = error
            )
        )
        
        _state.value = _state.value.copy(isFormValid = isFormValid())
        updateMainButtonState()
    }

    override fun onCloseClicked() {
        onOutput(AuthComponent.Output.OnBackPressed)
    }

    private fun isFormValid(): Boolean {
        val state = _state.value
        return state.login.text.isNotEmpty() && 
               state.login.text.contains("@") &&
               state.password.text.length >= 6
    }
}
