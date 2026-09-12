package settings

import auth.AuthRepository
import auth.UserState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import utils.AnalyticsScreenProvider
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface ManageAccountComponent : AnalyticsScreenProvider {
    val state: Value<State>

    fun onDeleteAccountClicked()
    fun onBackClicked()

    data class State(
        val account: Account? = null,
        val isLoading: Boolean = false
    )

    sealed interface Output {
        data object OnBackClicked : Output
        data object OnAccountDeleted : Output
    }
}

class DefaultManageAccountComponent(
    componentContext: ComponentContext,
    private val authRepository: AuthRepository,
    private val onOutput: OnOutput<ManageAccountComponent.Output>
) : ManageAccountComponent, ComponentContext by componentContext {

    private val _state = MutableValue(ManageAccountComponent.State())
    override val state: Value<ManageAccountComponent.State> = _state

    init {
        componentScope.safeLaunch {
            authRepository.userState.collect { userState ->
                _state.value = _state.value.copy(
                    account = when (userState) {
                        is UserState.LoggedIn -> Account(
                            name = userState.user.name,
                            email = userState.user.email,
                            avatarURL = userState.user.avatarURL
                        )

                        else -> null
                    }
                )
            }
        }
    }

    override fun onDeleteAccountClicked() {
        componentScope.safeLaunch { // todo: replace by button state
            _state.value = _state.value.copy(isLoading = true)
            try {
                authRepository.deleteAccount()
                onOutput(ManageAccountComponent.Output.OnAccountDeleted)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    override fun onBackClicked() {
        onOutput(ManageAccountComponent.Output.OnBackClicked)
    }

    override fun getScreenName(): String = "manage_account"
}
