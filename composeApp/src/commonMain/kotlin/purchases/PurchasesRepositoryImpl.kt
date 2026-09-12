package purchases

import com.revenuecat.purchases.kmp.LogLevel
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitLogIn
import com.revenuecat.purchases.kmp.ktx.awaitLogOut
import com.revenuecat.purchases.kmp.ktx.awaitOfferings
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.Package
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class PurchasesRepositoryImpl : PurchasesRepository, RevenueCatRepository {

    override suspend fun initialize(apiKey: String) {
        if (Purchases.isConfigured) return
        Purchases.logLevel = LogLevel.DEBUG
        val configuration = PurchasesConfiguration.Builder(apiKey)
            .build()
        Purchases.configure(configuration)
    }

    override suspend fun getOffers(): List<Package> = withContext(Dispatchers.IO) {
        if (!Purchases.isConfigured) return@withContext emptyList()
        val offerings = Purchases.sharedInstance.awaitOfferings()
        offerings.current?.availablePackages ?: emptyList()
    }

    override suspend fun purchasePackage(packageId: String) {
        if (!Purchases.isConfigured) return
        val offerings = Purchases.sharedInstance.awaitOfferings()
        val packageToPurchase = offerings.current?.availablePackages?.find { it.identifier == packageId }

        packageToPurchase?.let {
            Purchases.sharedInstance.awaitPurchase(it)
        }
    }

    override suspend fun restorePurchases() {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.awaitRestore()
    }

    override suspend fun identify(userId: String) {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.awaitLogIn(userId)
    }

    override suspend fun logout() {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.awaitLogOut()
    }

    override suspend fun reset() {
        // For account deletion, we should log out
        logout()
    }

    override suspend fun getCustomerInfo(): CustomerInfo {
        if (!Purchases.isConfigured) throw IllegalStateException("Purchases not configured")
        return Purchases.sharedInstance.awaitCustomerInfo()
    }
}