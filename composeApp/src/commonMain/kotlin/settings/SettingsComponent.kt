package settings

import auth.AuthRepository
import auth.UserState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import purchases.SubscriptionManager
import utils.OnOutput
import utils.PlatformInteractionRepository
import utils.componentScope
import utils.safeLaunch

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
        componentScope.safeLaunch {
            settings.value = Settings(
                account = authState.value.toAccount(),
                currentPlan = settingsRepository.getCurrentPlan(),
                language = settingsRepository.getLanguage()
            )
        }

        componentScope.safeLaunch {
            settingsRepository.languageFlow.collect { language ->
                settings.value = settings.value.copy(language = language)
            }
        }

        componentScope.safeLaunch {
            authState.collect {
                settings.value = settings.value.copy(account = it.toAccount())
            }
        }

        componentScope.safeLaunch {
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
        platformInteractionRepository.openLink("https://drive.google.com/file/d/1S8pEHdVr6gFLNUZy6fUqZCgMkCjw44qg/view?usp=sharing")
    }

    override fun onTermsOfServiceClicked() {
        platformInteractionRepository.openLink("https://dictionary.xaenox.dev/terms-of-service")
    }

    override fun onHelpCenterClicked() {
        platformInteractionRepository.openLink("mailto:dictionary-support@xaenox.dev?subject=Dictionary Help")
    }

    override fun onSignInClicked() {
        if (authState.value is UserState.LoggedIn) {
            onOutput(SettingsComponent.Output.NavigateToManageAccount)
        } else {
            onOutput(SettingsComponent.Output.OnAuthClicked)
        }
    }

    override fun onLogoutClicked() {
        onOutput(SettingsComponent.Output.OnAuthClicked)
        componentScope.safeLaunch {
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
        componentScope.safeLaunch {
            settingsRepository.setLanguage(language)
        }
    }

    private fun UserState.toAccount() = if (this is UserState.LoggedIn) {
        Account(
            name = user.name,
            email = user.email,
            avatarURL = user.avatarURL
        )
    } else {
        null
    }
}
