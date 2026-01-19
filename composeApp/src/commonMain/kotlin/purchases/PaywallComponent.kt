package purchases

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.revenuecat.purchases.kmp.models.Package
import error.domain.ErrorHandler
import utils.AnalyticsScreenProvider
import utils.componentScope
import utils.safeLaunch

interface PaywallComponent : AnalyticsScreenProvider {
    val state: Value<State>

    fun onPackageSelected(pck: Package)
    fun onRestorePurchases()
    fun onDismiss()

    data class State(
        val packages: List<Package> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    sealed interface Output {
        data object Dismissed : Output
        data class PurchaseCompleted(val pck: Package) : Output
    }
}

class DefaultPaywallComponent(
    componentContext: ComponentContext,
    private val subscriptionManager: SubscriptionManager,
    private val errorHandler: ErrorHandler,
    private val onOutput: (PaywallComponent.Output) -> Unit
) : ComponentContext by componentContext, PaywallComponent {

    override val state = MutableValue(PaywallComponent.State())

    init {
        loadPackages()
    }

    private fun loadPackages() {
        componentScope.safeLaunch(
            errorHandler = errorHandler
        ) {
            state.value = state.value.copy(isLoading = true)
            val packages = subscriptionManager.showPaywall()
            state.value = state.value.copy(
                packages = packages,
                isLoading = false
            )
        }
    }

    override fun onPackageSelected(pck: Package) {
        componentScope.safeLaunch(
            errorHandler = errorHandler,
            showError = false,
            onException = { e ->
                state.value = state.value.copy(error = e.message)
            }) {
            subscriptionManager.purchasePackage(pck.identifier)
            onOutput(PaywallComponent.Output.PurchaseCompleted(pck))
        }
    }

    override fun onRestorePurchases() {
        componentScope.safeLaunch(
            errorHandler = errorHandler
        ) {
            subscriptionManager.restorePurchases()
        }
    }

    override fun onDismiss() {
        onOutput(PaywallComponent.Output.Dismissed)
    }

    override fun getScreenName(): String = "paywall"
}
