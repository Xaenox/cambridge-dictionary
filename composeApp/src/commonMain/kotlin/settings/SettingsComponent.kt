package settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.launch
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

    sealed interface Output {
        data object OnManageAccountClicked : Output
        data object OnUpgradeToPremiumClicked : Output
        data object OnNotificationClicked : Output
        data object OnAuthClicked : Output
    }

}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val platformInteractionRepository: PlatformInteractionRepository,
    private val settingsRepository: SettingsRepository,
    private val onOutput: OnOutput<SettingsComponent.Output>
) : ComponentContext by componentContext, SettingsComponent {
    override val settings: MutableValue<Settings> = MutableValue(Settings.mock())

    init {
        componentScope.launch {
            settings.value = Settings(
                account = settingsRepository.getAccount(),
                currentPlan = settingsRepository.getCurrentPlan(),
                language = settingsRepository.getLanguage()
            )
        }
    }

    override fun onManageAccountClicked() {
        onOutput(SettingsComponent.Output.OnManageAccountClicked)
    }

    override fun onUpgradeToPremiumClicked() {
        onOutput(SettingsComponent.Output.OnUpgradeToPremiumClicked)
    }

    override fun onNotificationClicked() {
        onOutput(SettingsComponent.Output.OnNotificationClicked)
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
        componentScope.launch {
            settingsRepository.singIn()
        }
    }

    override fun onLogoutClicked() {
        onOutput(SettingsComponent.Output.OnAuthClicked)
        componentScope.launch {
            settingsRepository.logOut()
        }
    }
}