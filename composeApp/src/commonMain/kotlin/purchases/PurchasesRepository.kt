package purchases

import com.revenuecat.purchases.kmp.models.Package

interface PurchasesRepository {
    suspend fun initialize(apiKey: String)
    suspend fun getOffers(): List<Package>
    suspend fun purchasePackage(packageId: String)
    suspend fun restorePurchases()
}