package purchases

import com.revenuecat.purchases.kmp.models.CustomerInfo

interface RevenueCatRepository {
    suspend fun initialize(apiKey: String)
    suspend fun identify(userId: String)
    suspend fun logout()
    suspend fun reset()
    suspend fun getCustomerInfo(): CustomerInfo
}
