package purchases

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.revenuecat.purchases.kmp.models.Package
import kotlinx.coroutines.launch
import utils.componentScope

interface PaywallComponent {
    val state: Value<State>
    
    fun onPackageSelected(package: Package)
    fun onRestorePurchases()
    fun onDismiss()
    
    data class State(
        val packages: List<Package> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )
    
    sealed interface Output {
        data object Dismissed : Output
        data class PurchaseCompleted(val package: Package) : Output
    }
}

class DefaultPaywallComponent(
    componentContext: ComponentContext,
    private val subscriptionManager: SubscriptionManager,
    private val onOutput: (PaywallComponent.Output) -> Unit
) : ComponentContext by componentContext, PaywallComponent {
    
    override val state = MutableValue(PaywallComponent.State())
    
    init {
        loadPackages()
    }
    
    private fun loadPackages() {
        componentScope.launch {
            state.value = state.value.copy(isLoading = true)
            val packages = subscriptionManager.showPaywall()
            state.value = state.value.copy(
                packages = packages,
                isLoading = false
            )
        }
    }
    
    override fun onPackageSelected(package: Package) {
        componentScope.launch {
            try {
                subscriptionManager.purchasePackage(package.identifier)
                onOutput(PaywallComponent.Output.PurchaseCompleted(package))
            } catch (e: Exception) {
                state.value = state.value.copy(error = e.message)
            }
        }
    }
    
    override fun onRestorePurchases() {
        componentScope.launch {
            subscriptionManager.restorePurchases()
        }
    }
    
    override fun onDismiss() {
        onOutput(PaywallComponent.Output.Dismissed)
    }
}
