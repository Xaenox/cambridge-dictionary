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
import error.domain.GoogleConfigurationError
import error.domain.GoogleCredentialsNotFoundError
import error.domain.GoogleRetryableError
import error.domain.GoogleUnsupportedError
import error.domain.ThirdPartyError
import error.domain.UserCancelledException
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
        val isSignIn: Boolean = true, // Default to Sign In mode (matches Settings entry point)
        val isFormValid: Boolean = false,
        val mainButton: Button = Button(text = AppStrings.auth.signInButton),
        val googleButton: Button = Button(text = AppStrings.auth.googleButton),
        val appleButton: Button = Button(text = AppStrings.auth.appleButton),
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

    // Track previous error states to avoid duplicate analytics events
    private var previousEmailHasError = false
    private var previousPasswordHasError = false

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
                    text = AppStrings.auth.signInButton,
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
                    text = AppStrings.auth.signUpButton,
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
                    val wasHandled = handleGoogleAuthError(error)
                    if (!wasHandled) {
                        Logger.w("Google sign in returned null data")
                        AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, "null_data", error)
                    }
                }
            } catch (e: Exception) {
                val wasHandled = handleGoogleAuthError(e)
                if (!wasHandled) {
                    // Only track failed event and rethrow if error wasn't handled (e.g., shown as fallback sheet)
                    AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, e.toAnalyticsInfo())
                    throw e
                }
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

        // Track validation error only when error state changes from valid to invalid
        val currentHasError = error != null && value.isNotEmpty()
        if (currentHasError && !previousEmailHasError) {
            AnalyticsEvents.trackAuthFormValidationError(analytics, "email_$error", value)
        }
        previousEmailHasError = currentHasError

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

        // Track validation error only when error state changes from valid to invalid
        val currentHasError = error != null && value.isNotEmpty()
        if (currentHasError && !previousPasswordHasError) {
            AnalyticsEvents.trackAuthFormValidationError(analytics, "password_$error", "size is ${value.length}")
        }
        previousPasswordHasError = currentHasError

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

    /**
     * Handle Google auth errors.
     * @return true if error was handled (e.g., fallback sheet shown), false if error should propagate
     */
    private fun handleGoogleAuthError(error: Throwable): Boolean {
        Logger.w("Handling Google auth error: ${error::class.simpleName} - ${error.message}")

        return when (error) {
            is UserCancelledException -> {
                // User cancelled - don't show any error, just log
                Logger.d("User cancelled Google Sign-In")
                true
            }
            is GoogleCredentialsNotFoundError -> {
                Logger.d("No Google credentials found, showing fallback sheet")
                AnalyticsEvents.trackGoogleAuthFallbackShown(analytics, "no_account")
                _state.value = _state.value.copy(showGoogleFallbackSheet = true)
                true
            }
            is GoogleConfigurationError -> {
                Logger.e("Google configuration error - check SHA-1 and Client ID")
                AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, "configuration_error", error)
                componentScope.safeLaunch {
                    errorHandler.handle(error, showError = true)
                }
                true
            }
            is GoogleUnsupportedError -> {
                Logger.w("Device doesn't support Google Sign-In")
                AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, "unsupported_device", error)
                // Hide Google button and guide user to email
                _state.value = _state.value.copy(isGoogleAuthAvailable = false)
                componentScope.safeLaunch {
                    errorHandler.handle(error, showError = true)
                }
                true
            }
            is GoogleRetryableError -> {
                Logger.w("Google Sign-In was interrupted, user can retry")
                AnalyticsEvents.trackAuthGoogleLoginFailed(analytics, "interrupted", error)
                componentScope.safeLaunch {
                    errorHandler.handle(error, showError = true)
                }
                true
            }
            is ThirdPartyError -> {
                // Check both error message and cause message for credentials-related patterns
                val errorMessage = error.message?.lowercase() ?: ""
                val causeMessage = error.cause?.message?.lowercase() ?: ""
                val combinedMessage = "$errorMessage $causeMessage"

                val isCredentialsError = combinedMessage.contains("credential") ||
                        combinedMessage.contains("account") ||
                        combinedMessage.contains("sign_in_required") ||
                        combinedMessage.contains("no_credentials")

                if (isCredentialsError) {
                    Logger.d("ThirdPartyError with credentials issue, showing fallback sheet. Cause: ${error.cause?.message}")
                    AnalyticsEvents.trackGoogleAuthFallbackShown(analytics, "credentials_not_found")
                    _state.value = _state.value.copy(showGoogleFallbackSheet = true)
                    true
                } else {
                    Logger.w("ThirdPartyError without credentials pattern: ${error.message}, cause: ${error.cause?.message}")
                    false // Error should propagate to generic handler
                }
            }
            else -> {
                // Fallback: check error message for credentials-related patterns
                val errorMessage = error.message?.lowercase() ?: ""
                val isCredentialsError = errorMessage.contains("credential") ||
                        errorMessage.contains("account") ||
                        errorMessage.contains("sign_in_required")

                if (isCredentialsError) {
                    Logger.d("Detected credentials error from message, showing fallback sheet")
                    AnalyticsEvents.trackGoogleAuthFallbackShown(analytics, "credentials_not_found")
                    _state.value = _state.value.copy(showGoogleFallbackSheet = true)
                    true
                } else {
                    false // Error should propagate
                }
            }
        }
    }

    override fun getScreenName(): String = "auth"
}
