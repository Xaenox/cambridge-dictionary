package auth

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.Button
import components.TextField
import components.safeLaunchWithLoading
import error.domain.ErrorHandler
import error.domain.GoogleCredentialsNotFoundError
import error.domain.toAnalyticsInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import utils.AnalyticsScreenProvider
import utils.Logger
import utils.OnOutput
import utils.PlatformSettingsHandler
import utils.componentScope
import utils.safeLaunch
import localization.AppStrings
import localization.String

interface AuthComponent : AnalyticsScreenProvider {
    val state: Value<State>
    
    fun onLoginChanged(value: String)
    fun onPasswordChanged(value: String)
    fun onLoginClicked()
    fun onGoogleAuthClicked()
    fun onAppleAuthClicked() 
    fun onSignUpClicked()
    fun onSignInClicked()
    fun onCloseClicked()
    fun onOpenDeviceSettings()
    fun onSwitchToEmailAuth()
    fun onDismissGoogleFallbackSheet()

    data class State(
        val login: TextField = TextField(text = "", label = "Email", minLength = 1),
        val password: TextField = TextField(text = "", label = "Password", minLength = 6),
        val isSignIn: Boolean = false,
        val isFormValid: Boolean = false,
        val mainButton: Button = Button(text = "Sign Up"),
        val googleButton: Button = Button(text = "Continue with Google"),
        val appleButton: Button = Button(text = "Continue with Apple"),
        val showGoogleFallbackSheet: Boolean = false,
        val isGoogleAuthAvailable: Boolean = true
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
    private val platformSettingsHandler: PlatformSettingsHandler,
    private val errorHandler: ErrorHandler,
    private val analytics: AnalyticsTracker,
    private val onOutput: OnOutput<AuthComponent.Output>
) : AuthComponent, ComponentContext by componentContext {

    private val _state = MutableValue(AuthComponent.State())
    override val state: Value<AuthComponent.State> = _state
    
    private val mainButtonState = MutableStateFlow(_state.value.mainButton)
    private val googleButtonState = MutableStateFlow(_state.value.googleButton) 
    private val appleButtonState = MutableStateFlow(_state.value.appleButton)

    init {
        // Track that auth screen was shown
        AnalyticsEvents.trackAuthScreenShown(analytics, if (_state.value.isSignIn) "sign_in" else "sign_up")
        
        componentScope.safeLaunch {
            mainButtonState.collect { button ->
                _state.value = _state.value.copy(mainButton = button)
            }
        }
        componentScope.safeLaunch {
            googleButtonState.collect { button ->
                _state.value = _state.value.copy(googleButton = button)
            }
        }
        componentScope.safeLaunch {
            appleButtonState.collect { button ->
                _state.value = _state.value.copy(appleButton = button)
            }
        }
    }

    override fun onLoginClicked() {
        val currentState = state.value
        val authMode = if (currentState.isSignIn) "sign_in" else "sign_up"
        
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
        
        AnalyticsEvents.trackAuthEmailLoginAttempted(analytics, authMode)
        
        componentScope.safeLaunchWithLoading(mainButtonState, errorHandler) {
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
                
                AnalyticsEvents.trackAuthEmailLoginSuccess(analytics, authMode)
                withContext(Dispatchers.Main) {
                    onOutput(AuthComponent.Output.OnLoginFinished)
                }
            } catch (e: Exception) {
                AnalyticsEvents.trackAuthEmailLoginFailed(analytics, authMode, e::class.simpleName ?: "UnknownError")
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
        
        AnalyticsEvents.trackAuthModeSwitched(analytics, "sign_in")
        
        _state.value = _state.value.copy(
            isSignIn = true
        )
        componentScope.safeLaunch {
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
        
        AnalyticsEvents.trackAuthModeSwitched(analytics, "sign_up")
        
        _state.value = _state.value.copy(
            isSignIn = false
        )
        componentScope.safeLaunch {
            mainButtonState.emit(
                mainButtonState.value.copy(
                    text = "Sign Up",
                    isEnabled = _state.value.isFormValid
                )
            )
        }
    }

    override fun onAppleAuthClicked() {
        componentScope.safeLaunchWithLoading(appleButtonState, errorHandler) {
            authRepository.signInWithApple()
            withContext(Dispatchers.Main) {
                onOutput(AuthComponent.Output.OnLoginFinished)
            }
        }
    }

    override fun onGoogleAuthClicked() {
        Logger.d("Google auth clicked")
        AnalyticsEvents.trackAuthGoogleLoginAttempted(analytics, isFormValid())
        
        componentScope.safeLaunchWithLoading(googleButtonState, errorHandler) {
            try {
                val signInResult = googleAuthUiProvider.signIn()
                if (signInResult.isSuccess) {
                    val googleSignInData = signInResult.getOrNull() ?: error("Google sign in data is null")
                    Logger.d("Google sign in successful, proceeding with Firebase auth")
                    authRepository.signInWithGoogle(googleSignInData.idToken, null)
                    AnalyticsEvents.trackAuthGoogleLoginSuccess(analytics)
                    withContext(Dispatchers.Main) {
                        onOutput(AuthComponent.Output.OnLoginFinished)
                    }
                    Logger.i("Google authentication completed")
                } else {
                    val error = signInResult.exceptionOrNull() ?: error("Google sign in failed with null error")
                    handleGoogleAuthError(error)
                    Logger.w("Google sign in returned null data")
                    AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, "null_data", error)
                }
            } catch (e: Exception) {
                handleGoogleAuthError(e)
                AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, e.toAnalyticsInfo())
                throw e
            }
        }
    }

    private fun updateMainButtonState() {
        componentScope.safeLaunch {
            mainButtonState.emit(
                mainButtonState.value.copy(isEnabled = _state.value.isFormValid)
            )
        }
    }

    override fun onLoginChanged(value: String) {
        val error = when {
            value.isEmpty() -> "Email cannot be empty"
            !value.contains("@") -> "Invalid email format"
            else -> null
        }
        
        // Track validation errors
        if (error != null && value.isNotEmpty()) {
            AnalyticsEvents.trackAuthFormValidationError(analytics, "email_$error", value)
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
        
        // Track validation errors
        if (error != null && value.isNotEmpty()) {
            AnalyticsEvents.trackAuthFormValidationError(analytics, "password_$error", "size is ${value.length}")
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
        val authMode = if (_state.value.isSignIn) "sign_in" else "sign_up"
        AnalyticsEvents.trackAuthScreenClosed(analytics, authMode)
        onOutput(AuthComponent.Output.OnBackPressed)
    }

    private fun isFormValid(): Boolean {
        val state = _state.value
        val isValid = state.login.text.isNotEmpty() &&
               state.login.text.contains("@") &&
               state.password.text.length >= 6

        return isValid
    }

    override fun onOpenDeviceSettings() {
        Logger.d("Opening device settings for Google account")
        AnalyticsEvents.trackGoogleAuthSettingsOpened(analytics)

        componentScope.safeLaunch {
            val success = platformSettingsHandler.openGoogleAccountSettings()
            if (success) {
                Logger.d("Successfully opened device settings")
                // Dismiss the sheet after opening settings
                onDismissGoogleFallbackSheet()
            } else {
                Logger.w("Failed to open device settings")
                // Keep the sheet open so user can try the email option
            }
        }
    }

    override fun onSwitchToEmailAuth() {
        Logger.d("Switching to email auth instead of Google")
        AnalyticsEvents.trackGoogleAuthSwitchedToEmail(analytics)
        _state.value = _state.value.copy(
            showGoogleFallbackSheet = false,
            isGoogleAuthAvailable = true
        )
    }

    override fun onDismissGoogleFallbackSheet() {
        Logger.d("Dismissing Google fallback sheet")
        _state.value = _state.value.copy(showGoogleFallbackSheet = false)
    }

    private fun handleGoogleAuthError(error: Throwable) {
        Logger.w("Handling Google auth error: ${error.message}")

        // Check if this is a credentials not found error
        val errorMessage = error.message?.lowercase() ?: ""
        val isCredentialsError = errorMessage.contains("credential") ||
                                errorMessage.contains("account") ||
                                errorMessage.contains("sign_in_required")

        if (isCredentialsError) {
            Logger.d("Detected credentials error, showing fallback sheet")
            AnalyticsEvents.trackGoogleAuthFallbackShown(analytics, "credentials_not_found")
            _state.value = _state.value.copy(showGoogleFallbackSheet = true)
        } else {
            // Let the error propagate up to be handled by safeLaunchWithLoading
            throw error
        }
    }

    override fun getScreenName(): String = "auth"
}
