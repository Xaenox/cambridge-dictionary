package purchases

import com.revenuecat.purchases.kmp.datetime.expirationInstant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import utils.safeRun

class SubscriptionManager(
    private val revenueCatRepository: RevenueCatRepository,
    private val purchasesRepository: PurchasesRepository
) {
    private val _subscriptionState = MutableStateFlow<SubscriptionState>(SubscriptionState.Loading)
    val subscriptionState: StateFlow<SubscriptionState> = _subscriptionState

    suspend fun initialize(apiKey: String) {
        if (apiKey.isBlank()) {
            _subscriptionState.value = SubscriptionState.Free
            return
        }
        safeRun(onException = {
            _subscriptionState.value = SubscriptionState.Free
            throw it
        }) {
            purchasesRepository.initialize(apiKey)
            revenueCatRepository.initialize(apiKey)
            checkSubscriptionStatus()
        }
    }

    suspend fun showPaywall(): List<com.revenuecat.purchases.kmp.models.Package> {
        return purchasesRepository.getOffers()
    }

    suspend fun purchasePackage(packageId: String) {
        purchasesRepository.purchasePackage(packageId)
        checkSubscriptionStatus()
    }

    suspend fun restorePurchases() {
        safeRun(onException = {
            _subscriptionState.value = SubscriptionState.Free
            throw it
        }) {
            purchasesRepository.restorePurchases()
            checkSubscriptionStatus()
        }
    }

    private suspend fun checkSubscriptionStatus() {
        safeRun(onException = {
            _subscriptionState.value = SubscriptionState.Free
            throw it
        }) {
            val customerInfo = revenueCatRepository.getCustomerInfo()
            val premiumEntitlement = customerInfo.entitlements.all["premium"]

            _subscriptionState.value = if (premiumEntitlement?.isActive == true) {
                SubscriptionState.Premium(
                    expirationDate = premiumEntitlement.expirationInstant?.toString()
                )
            } else {
                SubscriptionState.Free
            }
        }
    }

    fun isPremiumUser(): Boolean {
        return subscriptionState.value is SubscriptionState.Premium
    }

}

sealed interface SubscriptionState {
    data object Loading : SubscriptionState
    data object Free : SubscriptionState
    data class Premium(val expirationDate: String? = null) : SubscriptionState
}
