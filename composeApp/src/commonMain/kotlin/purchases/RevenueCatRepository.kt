package purchases

interface RevenueCatRepository {
    suspend fun identify(userId: String)
    suspend fun logout()
    suspend fun reset()
}
