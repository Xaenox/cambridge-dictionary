package purchases

import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitLogIn
import com.revenuecat.purchases.kmp.ktx.awaitLogOut

class RevenueCatRepositoryImpl : RevenueCatRepository {
    override suspend fun initialize(apiKey: String) {
        val configuration = PurchasesConfiguration.Builder(apiKey)
            .build()
        Purchases.configure(configuration)
    }

    override suspend fun identify(userId: String) {
        Purchases.sharedInstance.awaitLogIn(userId)
    }

    override suspend fun logout() {
        Purchases.sharedInstance.awaitLogOut()
    }

    override suspend fun reset() {
        // For account deletion, we should log out
        logout()
    }

    override suspend fun getCustomerInfo(): CustomerInfo {
        return Purchases.sharedInstance.awaitCustomerInfo()
    }
}
