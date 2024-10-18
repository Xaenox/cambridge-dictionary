package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import utils.OnOutput
import utils.componentScope

interface AuthComponent {

    val state: Value<AuthState>

    fun onLoginChanged(value: String)
    fun onPasswordChanged(value: String)
    fun onTermsAccepted(value: Boolean)
    fun onPasswordReset()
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

    private val password = MutableStateFlow<String>("")
    private val login = MutableStateFlow<String>("")
    private val terms = MutableStateFlow<Boolean>(false)

    override val state: MutableValue<AuthState> =
        MutableValue<AuthState>(AuthState("", "", false, false))

    override fun onSignInClicked() {
        componentScope.launch(Dispatchers.IO) {
            authRepository.signInWithLoginPassword(login.value, password.value)
        }
    }

    override fun onSignUpClicked() {
        componentScope.launch(Dispatchers.IO) {
            authRepository.signUpWithLoginPassword(login.value, password.value)
        }
    }

    override fun onPasswordReset() {
        componentScope.launch(Dispatchers.IO) {
            authRepository.passwordReset(login.value)
        }
    }

    override fun onAppleAuthClicked() {
        TODO("Not yet implemented")
    }

    override fun onGoogleAuthClicked() {
        componentScope.launch(Dispatchers.IO) {
            val googleSignInData = googleAuthUiProvider.signIn()
            googleSignInData?.let { authRepository.signInWithGoogle(it.idToken, null) }
        }
    }

    override fun onLoginChanged(value: String) {
        login.value = value
    }

    override fun onPasswordChanged(value: String) {
        password.value = value
    }

    override fun onTermsAccepted(value: Boolean) {
        terms.value = value
    }
}

data class AuthState(
    val login: String,
    val password: String,
    val isTermsAccepted: Boolean,
    val isAvailableToLogin: Boolean
)