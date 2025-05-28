package analytics

import storage.LocalStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manager for generating and storing anonymous IDs for unauthorized users.
 * This class ensures that each unauthorized user has a unique, persistent ID for analytics tracking.
 * Uses platform-specific device identifiers instead of random generation.
 */
@Deprecated("No need")
class AnonymousIdManager(
    private val localStorage: LocalStorage,
    private val deviceIdProvider: DeviceIdProvider
) {
    private val _anonymousId = MutableStateFlow<String?>(null)
    val anonymousId: StateFlow<String?> = _anonymousId.asStateFlow()

    /**
     * Get the anonymous ID for the current user.
     * If no ID exists, a device-specific ID will be used and stored.
     * @return The anonymous ID
     */
    suspend fun getAnonymousId(): String {
        val storedId = localStorage.getCacheData(ANONYMOUS_ID_KEY)
        return if (storedId.isNullOrEmpty()) {
            val deviceId = deviceIdProvider.getDeviceId()
            val newId = "anon-$deviceId"
            localStorage.storeCacheData(ANONYMOUS_ID_KEY, newId)
            _anonymousId.value = newId
            newId
        } else {
            _anonymousId.value = storedId
            storedId
        }
    }

    /**
     * Clear the anonymous ID.
     * This should be called when a user logs in, as they no longer need an anonymous ID.
     */
    suspend fun clearAnonymousId() {
        localStorage.clearData(ANONYMOUS_ID_KEY)
        _anonymousId.value = null
    }

    companion object {
        private const val ANONYMOUS_ID_KEY = "anonymous_user_id"
    }
}
