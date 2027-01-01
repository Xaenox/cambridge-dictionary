package settings

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import auth.AuthRepository
import auth.UserState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import purchases.SubscriptionManager
import utils.AnalyticsScreenProvider
import utils.appInfo.AppInfoProvider
import utils.OnOutput
import utils.PlatformInteractionRepository
import utils.componentScope
import utils.safeLaunch

interface SettingsComponent : AnalyticsScreenProvider {

    val settings: Value<Settings>
    val isDeveloperSectionVisible: Boolean
    val isCatalogVisible: Value<Boolean>
    fun onCatalogClicked()
    fun onCatalogClosed()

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
        data object OnFeedbackClicked : Output
    }
}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val platformInteractionRepository: PlatformInteractionRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val subscriptionManager: SubscriptionManager,
    private val analytics: AnalyticsTracker,
    appInfoProvider: AppInfoProvider,
    private val onOutput: OnOutput<SettingsComponent.Output>
) : ComponentContext by componentContext, SettingsComponent {
    override val settings: MutableValue<Settings> = MutableValue(Settings.mock())
    override val isDeveloperSectionVisible = appInfoProvider.isDebugBuild
    private val _isCatalogVisible = MutableValue(false)
    override val isCatalogVisible: Value<Boolean> = _isCatalogVisible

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

    override fun onCatalogClicked() {
        if (isDeveloperSectionVisible) _isCatalogVisible.value = true
    }

    override fun onCatalogClosed() {
        _isCatalogVisible.value = false
    }

    override fun onManageAccountClicked() {
        val isAuthenticated = authState.value is UserState.LoggedIn
        AnalyticsEvents.trackSettingsManageAccountClicked(analytics, isAuthenticated)
        
        if (isAuthenticated) {
            onOutput(SettingsComponent.Output.NavigateToManageAccount)
        } else {
            onOutput(SettingsComponent.Output.OnAuthClicked)
        }
    }

    override fun onUpgradeToPremiumClicked() {
        onOutput(SettingsComponent.Output.OnUpgradeToPremiumClicked)
    }

    override fun onNotificationClicked() {
        val isAuthenticated = authState.value is UserState.LoggedIn
        AnalyticsEvents.trackSettingsNotificationsClicked(analytics, isAuthenticated)
        onOutput(SettingsComponent.Output.NavigateToNotifications)
    }

    override fun onPrivacyPolicyClicked() {
        AnalyticsEvents.trackSettingsPrivacyPolicyClicked(analytics)
        platformInteractionRepository.openLink("https://drive.google.com/file/d/1S8pEHdVr6gFLNUZy6fUqZCgMkCjw44qg/view?usp=sharing")
    }

    override fun onTermsOfServiceClicked() {
        platformInteractionRepository.openLink("https://dictionary.xaenox.dev/terms-of-service")
    }

    override fun onHelpCenterClicked() {
        AnalyticsEvents.trackSettingsHelpCenterClicked(analytics)
        onOutput(SettingsComponent.Output.OnFeedbackClicked)
    }

    override fun onSignInClicked() {
        AnalyticsEvents.trackSettingsSignInClicked(analytics)
        if (authState.value is UserState.LoggedIn) {
            onOutput(SettingsComponent.Output.NavigateToManageAccount)
        } else {
            onOutput(SettingsComponent.Output.OnAuthClicked)
        }
    }

    override fun onLogoutClicked() {
        AnalyticsEvents.trackSettingsSignOutClicked(analytics)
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
        val previousLanguage = settings.value.language.name
        AnalyticsEvents.trackSettingsLanguageChanged(analytics, previousLanguage, language.name)
        componentScope.safeLaunch {
            settingsRepository.setLanguage(language)
        }
    }

    override fun getScreenName(): String = "settings"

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
