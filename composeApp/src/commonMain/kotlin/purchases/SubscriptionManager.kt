package purchases

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SubscriptionManager(
    private val revenueCatRepository: RevenueCatRepository,
    private val purchasesRepository: PurchasesRepository
) {
    private val _subscriptionState = MutableStateFlow<SubscriptionState>(SubscriptionState.Loading)
    val subscriptionState: StateFlow<SubscriptionState> = _subscriptionState

    suspend fun initialize(apiKey: String) {
        purchasesRepository.initialize(apiKey)
        checkSubscriptionStatus()
    }

    suspend fun showPaywall(): List<com.revenuecat.purchases.kmp.models.Package> {
        return purchasesRepository.getOffers()
    }

    suspend fun purchasePackage(packageId: String) {
        purchasesRepository.purchasePackage(packageId)
        checkSubscriptionStatus()
    }

    suspend fun restorePurchases() {
        purchasesRepository.restorePurchases()
        checkSubscriptionStatus()
    }

    private suspend fun checkSubscriptionStatus() {
        // Here you would implement the logic to check subscription status
        // This would typically involve checking RevenueCat's customer info
        // For now, we'll use a placeholder
        _subscriptionState.value = SubscriptionState.Free
    }
}

sealed interface SubscriptionState {
    data object Loading : SubscriptionState
    data object Free : SubscriptionState
    data class Premium(val expirationDate: String? = null) : SubscriptionState
}
