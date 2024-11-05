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
import utils.Logger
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
        Logger.d(
            message = "Login button clicked",
            tag = "AuthComponent",
            context = mapOf(
                "isSignIn" to currentState.isSignIn,
                "login" to currentState.login.text,
                "hasPassword" to currentState.password.text.isNotEmpty(),
                "isFormValid" to currentState.isFormValid
            )
        )
        
        componentScope.safeLaunchWithLoading(mainButtonState) {
            try {
                if (currentState.isSignIn) {
                    Logger.d(
                        message = "Attempting sign in with email",
                        tag = "AuthComponent",
                        context = mapOf(
                            "login" to currentState.login.text
                        )
                    )
                    authRepository.signInWithLoginPassword(currentState.login.text, currentState.password.text)
                    Logger.i(
                        message = "Sign in successful",
                        tag = "AuthComponent",
                        context = mapOf(
                            "login" to currentState.login.text
                        )
                    )
                } else {
                    Logger.d("Attempting sign up with email")
                    authRepository.signUpWithLoginPassword(currentState.login.text, currentState.password.text)
                    Logger.i("Sign up successful")
                }
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            } catch (e: Exception) {
                Logger.e("Authentication failed", throwable = e)
                throw e
            }
        }
    }

    override fun onSignInClicked() {
        Logger.d(
            message = "Switching to Sign In mode",
            tag = "AuthComponent",
            context = mapOf(
                "previousMode" to "SignUp",
                "login" to _state.value.login.text
            )
        )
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
        Logger.d(
            message = "Switching to Sign Up mode",
            tag = "AuthComponent",
            context = mapOf(
                "previousMode" to "SignIn",
                "login" to _state.value.login.text
            )
        )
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
        Logger.d("Google auth clicked")
        componentScope.safeLaunchWithLoading(googleButtonState) {
            try {
                val googleSignInData = googleAuthUiProvider.signIn()
                googleSignInData?.let {
                    Logger.d("Google sign in successful, proceeding with Firebase auth")
                    authRepository.signInWithGoogle(it.idToken, null)
                    withContext(Dispatchers.Main) {
                        onOutput(AuthComponent.Output.OnLoginFinished)
                    }
                    Logger.i("Google authentication completed")
                } ?: Logger.w("Google sign in returned null data")
            } catch (e: Exception) {
                Logger.e("Google authentication failed", throwable = e)
                throw e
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
        val isValid = state.login.text.isNotEmpty() && 
               state.login.text.contains("@") &&
               state.password.text.length >= 6
        Logger.v(
            message = "Form validation result",
            tag = "AuthComponent",
            context = mapOf(
                "isValid" to isValid,
                "emailPresent" to state.login.text.isNotEmpty(),
                "emailHasAt" to state.login.text.contains("@"),
                "passwordLength" to state.password.text.length,
                "passwordValid" to (state.password.text.length >= 6)
            )
        )
        return isValid
    }
}
