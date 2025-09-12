package analytics

import org.koin.core.component.KoinComponent

interface UserIdManager: UserIdProvider {
    fun setUserId(userId: String?)
}

class UserIdManagerImpl(
    private val deviceIdProvider: DeviceIdProvider,
) : UserIdManager, KoinComponent {

    private var userId: String? = null

    val userIdConsumers: List<UserIdConsumer>
        get() = getKoin().getAll()

    override suspend fun getUserId(): String {
        return userId ?: deviceIdProvider.getDeviceId()
    }

    override fun setUserId(userId: String?) {
        this.userId = userId
        userIdConsumers.forEach { it.setUserId(userId) }
    }
}