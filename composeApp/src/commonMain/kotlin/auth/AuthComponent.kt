package auth

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.Value
import utils.OnOutput

interface AuthComponent {

    val state: Value<AuthState>

    fun onLoginChanged(login: String)
    fun onPasswordChanged(password: String)
    fun onTermsAccepted(bool: Boolean)
    fun onSignInClicked()
    fun onSignUpClicked()
    fun onGoogleAuthClicked()

    sealed interface Output {
        data object OnBackPressed : Output

        data object OnLoginFinished : Output
    }
}

class DefaultAuthComponent(
    componentContext: ComponentContext,
    private val authRepository: AuthRepository,
    private val onOutput: OnOutput<AuthComponent.Output>
) : AuthComponent, ComponentContext by componentContext {

    override val state: Value<AuthState>
        get() = TODO("Not yet implemented")

    override fun onSignInClicked() {
        TODO("Not yet implemented")
    }

    override fun onSignUpClicked() {
        TODO("Not yet implemented")
    }

    override fun onGoogleAuthClicked() {
        TODO("Not yet implemented")
    }

    override fun onLoginChanged(login: String) {
        TODO("Not yet implemented")
    }

    override fun onPasswordChanged(password: String) {
        TODO("Not yet implemented")
    }

    override fun onTermsAccepted(bool: Boolean) {
        TODO("Not yet implemented")
    }
}

data class AuthState(
    val login: String,
    val password: String,
    val isTermsAccepted: Boolean,
    val isAvailableToLogin: Boolean
)