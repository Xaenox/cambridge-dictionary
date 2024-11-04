package purchases

import android.content.Context
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.ktx.awaitOfferings
import com.revenuecat.purchases.kmp.models.Package
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidPurchasesRepository(
    private val context: Context
) : PurchasesRepository {

    override suspend fun initialize(apiKey: String) {
        Purchases.configure(PurchasesConfiguration.Builder(apiKey).build())
    }

    override suspend fun getOffers(): List<Package> = withContext(Dispatchers.IO) {
        val offerings = Purchases.sharedInstance.awaitOfferings()
        offerings.current?.availablePackages ?: emptyList()
    }

    override suspend fun purchasePackage(packageId: String) {
        val offerings = Purchases.sharedInstance.awaitOfferings()
        val packageToPurchase = offerings.current?.availablePackages?.find { it.identifier == packageId }

        packageToPurchase?.let {
            Purchases.sharedInstance.awaitPurchase(it)
        }
    }

    override suspend fun restorePurchases() {
        Purchases.sharedInstance.awaitRestore()
    }
}