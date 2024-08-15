package settings

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import utils.OnOutput

interface SettingsComponent {

    val settings: Value<Settings>

    fun onManageAccountClicked()

    fun onUpgradeToProClicked()

    fun onNotificationClicked()

    fun onPrivacyPolicyClicked()

    fun onTermsOfUseClicked()

    fun onHelpCenterClicked()

    fun onSignInClicked()

    fun onLogoutClicked()

    sealed interface Output

}

class DefaultSettingsComponent(
    componentContext: ComponentContext,
    private val onOutput: OnOutput<SettingsComponent.Output>
) : ComponentContext by componentContext, SettingsComponent {
    override val settings: MutableValue<Settings> = MutableValue(Settings.mock())

    init {

    }

    override fun onManageAccountClicked() {
        TODO("Not yet implemented")
    }

    override fun onUpgradeToProClicked() {
        TODO("Not yet implemented")
    }

    override fun onNotificationClicked() {
        TODO("Not yet implemented")
    }

    override fun onPrivacyPolicyClicked() {
        TODO("Not yet implemented")
    }

    override fun onTermsOfUseClicked() {
        TODO("Not yet implemented")
    }

    override fun onHelpCenterClicked() {
        TODO("Not yet implemented")
    }

    override fun onSignInClicked() {
        TODO("Not yet implemented")
    }

    override fun onLogoutClicked() {
        TODO("Not yet implemented")
    }
}