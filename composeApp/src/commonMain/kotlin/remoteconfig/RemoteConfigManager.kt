package remoteconfig

import remoteconfig.domain.usecase.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Manager class for accessing remote config values.
 * This class provides a clean API for accessing remote config values.
 * It follows the Facade pattern and uses use cases to access remote config values.
 */
class RemoteConfigManager(
    private val initializeRemoteConfigUseCase: InitializeRemoteConfigUseCase,
    private val fetchAndActivateRemoteConfigUseCase: FetchAndActivateRemoteConfigUseCase,
    private val isAdMobEnabledUseCase: IsAdMobEnabledUseCase,
    private val getBooleanConfigUseCase: GetBooleanConfigUseCase,
    private val getStringConfigUseCase: GetStringConfigUseCase,
    private val getLongConfigUseCase: GetLongConfigUseCase,
    private val getDoubleConfigUseCase: GetDoubleConfigUseCase
) {
    private val initialFetch = CompletableDeferred<Boolean>()
    private var isInitialFetchStarted = false

    /**
     * Initialize the remote config system.
     * This should be called early in the app lifecycle.
     */
    fun initialize() {
        initializeRemoteConfigUseCase()
    }

    /**
     * Fetch and activate remote config values.
     * @param callback Called when fetch is complete with success status
     */
    fun fetchAndActivate(callback: (Boolean) -> Unit = {}) {
        isInitialFetchStarted = true
        fetchAndActivateRemoteConfigUseCase { success ->
            initialFetch.complete(success)
            callback(success)
        }
    }

    /** Wait at most five seconds at startup, then use activated/cached defaults offline. */
    suspend fun awaitInitialFetch(): Boolean = withTimeoutOrNull(INITIAL_FETCH_TIMEOUT_MILLIS) {
        if (!isInitialFetchStarted) fetchAndActivate()
        initialFetch.await()
    } ?: false

    /**
     * Check if ad mob is enabled based on A/B testing.
     * @return true if ad mob is enabled, false otherwise
     */
    fun isAdMobEnabled(): Boolean {
        return isAdMobEnabledUseCase()
    }

    /**
     * Get a boolean value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The boolean value from remote config, or defaultValue if not found
     */
    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return getBooleanConfigUseCase(key, defaultValue)
    }

    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    fun getString(key: String, defaultValue: String): String {
        return getStringConfigUseCase(key, defaultValue)
    }

    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    fun getLong(key: String, defaultValue: Long): Long {
        return getLongConfigUseCase(key, defaultValue)
    }

    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    fun getDouble(key: String, defaultValue: Double): Double {
        return getDoubleConfigUseCase(key, defaultValue)
    }

    companion object {
        private const val INITIAL_FETCH_TIMEOUT_MILLIS = 5_000L
    }
}
