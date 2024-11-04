package purchases

import com.revenuecat.purchases.kmp.Purchases

class RevenueCatRepositoryImpl : RevenueCatRepository {
    override suspend fun identify(userId: String) {
        Purchases.sharedInstance.logIn(userId)
    }

    override suspend fun logout() {
        Purchases.sharedInstance.logOut()
    }

    override suspend fun reset() {
        Purchases.sharedInstance.reset()
    }
}