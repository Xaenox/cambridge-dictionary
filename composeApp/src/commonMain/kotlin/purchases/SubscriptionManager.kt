package purchases

import com.revenuecat.purchases.kmp.datetime.expirationInstant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SubscriptionManager(
    private val revenueCatRepository: RevenueCatRepository,
    private val purchasesRepository: PurchasesRepository
) {
    private val _subscriptionState = MutableStateFlow<SubscriptionState>(SubscriptionState.Loading)
    val subscriptionState: StateFlow<SubscriptionState> = _subscriptionState

    suspend fun initialize(apiKey: String) {
        try {
            purchasesRepository.initialize(apiKey)
            revenueCatRepository.initialize(apiKey)
            checkSubscriptionStatus()
        } catch (e: Exception) {
            // Handle initialization error
            _subscriptionState.value = SubscriptionState.Free
        }
    }

    suspend fun showPaywall(): List<com.revenuecat.purchases.kmp.models.Package> {
        return try {
            purchasesRepository.getOffers()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun purchasePackage(packageId: String) {
        try {
            purchasesRepository.purchasePackage(packageId)
            checkSubscriptionStatus()
        } catch (e: Exception) {
            // Handle purchase error
            throw e
        }
    }

    suspend fun restorePurchases() {
        try {
            purchasesRepository.restorePurchases()
            checkSubscriptionStatus()
        } catch (e: Exception) {
            // Handle restore error
            _subscriptionState.value = SubscriptionState.Free
        }
    }

    suspend fun identifyUser(userId: String) {
        try {
            revenueCatRepository.identify(userId)
            checkSubscriptionStatus()
        } catch (e: Exception) {
            // Handle identification error
        }
    }

    suspend fun logout() {
        try {
            revenueCatRepository.logout()
            _subscriptionState.value = SubscriptionState.Free
        } catch (e: Exception) {
            // Handle logout error
        }
    }

    private suspend fun checkSubscriptionStatus() {
        try {
            val customerInfo = revenueCatRepository.getCustomerInfo()
            
            val premiumEntitlement = customerInfo.entitlements.all["premium"]
            
            _subscriptionState.value = if (premiumEntitlement?.isActive == true) {
                SubscriptionState.Premium(
                    expirationDate = premiumEntitlement.expirationInstant?.toString()
                )
            } else {
                SubscriptionState.Free
            }
        } catch (e: Exception) {
            _subscriptionState.value = SubscriptionState.Free
        }
    }

    fun isPremiumUser(): Boolean {
        return subscriptionState.value is SubscriptionState.Premium
    }

    suspend fun refreshSubscriptionStatus() {
        checkSubscriptionStatus()
    }
}

sealed interface SubscriptionState {
    data object Loading : SubscriptionState
    data object Free : SubscriptionState
    data class Premium(val expirationDate: String? = null) : SubscriptionState
}
