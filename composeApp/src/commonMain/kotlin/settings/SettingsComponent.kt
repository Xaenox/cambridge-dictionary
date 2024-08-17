package settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import utils.OnOutput
import utils.PlatformInteractionRepository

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
    }

}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val platformInteractionRepository: PlatformInteractionRepository,
    private val onOutput: OnOutput<SettingsComponent.Output>
) : ComponentContext by componentContext, SettingsComponent {
    override val settings: MutableValue<Settings> = MutableValue(Settings.mock())

    init {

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
        TODO("Not yet implemented")
    }

    override fun onLogoutClicked() {
        TODO("Not yet implemented")
    }
}