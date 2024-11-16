package settings

import auth.AuthRepository
import auth.UserState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.launch
import purchases.SubscriptionManager
import utils.OnOutput
import utils.PlatformInteractionRepository
import utils.componentScope

interface SettingsComponent {

    val settings: Value<Settings>

    fun onManageAccountClicked()

    fun onUpgradeToPremiumClicked()

    fun onNotificationClicked()

    fun onPrivacyPolicyClicked()

    fun onTermsOfServiceClicked()

    fun onHelpCenterClicked()

    fun onSignInClicked()

    fun onLogoutClicked()
    
    val isLanguageBottomSheetVisible: Value<Boolean>
    fun onLanguageSelectorClicked()
    fun onLanguageBottomSheetDismissed()
    fun onLanguageChanged(language: Language)

    sealed interface Output {
        data object NavigateToManageAccount : Output
        data object OnUpgradeToPremiumClicked : Output
        data object OnNotificationClicked : Output
        data object OnAuthClicked : Output
        data object NavigateToNotifications : Output
    }
}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val platformInteractionRepository: PlatformInteractionRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val subscriptionManager: SubscriptionManager,
    private val onOutput: OnOutput<SettingsComponent.Output>
) : ComponentContext by componentContext, SettingsComponent {
    override val settings: MutableValue<Settings> = MutableValue(Settings.mock())

    private val authState = authRepository.userState
    private val _isLanguageBottomSheetVisible = MutableValue(false)
    override val isLanguageBottomSheetVisible: Value<Boolean> = _isLanguageBottomSheetVisible

    init {
        // Add lifecycle observer for cleanup
        lifecycle.subscribe(object : Lifecycle.Callbacks {
            override fun onDestroy() {
                if (settingsRepository is DefaultSettingsRepository) {
                    settingsRepository.cleanup()
                }
            }
        })

        componentScope.launch {
            settings.value = Settings(
                account = authState.value.toAccount(),
                currentPlan = settingsRepository.getCurrentPlan(),
                language = settingsRepository.getLanguage()
            )
        }

        componentScope.launch {
            settingsRepository.languageFlow.collect { language ->
                settings.value = settings.value.copy(language = language)
            }
        }

        componentScope.launch {
            authState.collect {
                settings.value = settings.value.copy(account = it.toAccount())
            }
        }

        componentScope.launch {
            subscriptionManager.subscriptionState.collect { state ->
                settings.value = settings.value.copy(
                    subscriptionState = state
                )
            }
        }
    }

    override fun onManageAccountClicked() {
        if (authState.value is UserState.LoggedIn) {
            onOutput(SettingsComponent.Output.NavigateToManageAccount)
        } else {
            onOutput(SettingsComponent.Output.OnAuthClicked)
        }
    }

    override fun onUpgradeToPremiumClicked() {
        onOutput(SettingsComponent.Output.OnUpgradeToPremiumClicked)
    }

    override fun onNotificationClicked() {
        onOutput(SettingsComponent.Output.NavigateToNotifications)
    }

    override fun onPrivacyPolicyClicked() {
        platformInteractionRepository.openLink("https://google.com")
    }

    override fun onTermsOfServiceClicked() {
        platformInteractionRepository.openLink("https://google.com")
    }

    override fun onHelpCenterClicked() {
        platformInteractionRepository.openLink("https://google.com")
    }

    override fun onSignInClicked() {
        onOutput(SettingsComponent.Output.NavigateToManageAccount)
    }

    override fun onLogoutClicked() {
        onOutput(SettingsComponent.Output.OnAuthClicked)
        componentScope.launch {
            authRepository.logout()
        }
    }

    override fun onLanguageSelectorClicked() {
        _isLanguageBottomSheetVisible.value = true
    }

    override fun onLanguageBottomSheetDismissed() {
        _isLanguageBottomSheetVisible.value = false
    }

    override fun onLanguageChanged(language: Language) {
        componentScope.launch {
            settingsRepository.setLanguage(language)
        }
    }

    private fun UserState.toAccount() = if(this is UserState.LoggedIn) {
        Account(
            name = user.name,
            email = user.email,
            avatarURL = user.avatarURL
        )
    } else {
        null
    }
}
