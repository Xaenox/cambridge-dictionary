package remoteconfig

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Utility class for accessing remote config values.
 */
object RemoteConfigUtils : KoinComponent {
    private val remoteConfig: RemoteConfig by inject()

    /**
     * Initialize the remote config system.
     * This should be called early in the app lifecycle.
     */
    fun initialize() {
        remoteConfig.initialize()
    }

    /**
     * Fetch and activate remote config values.
     * @param callback Called when fetch is complete with success status
     */
    fun fetchAndActivate(callback: (Boolean) -> Unit = {}) {
        remoteConfig.fetchAndActivate(callback)
    }

    /**
     * Check if ad mob is enabled based on A/B testing.
     * @return true if ad mob is enabled, false otherwise
     */
    fun isAdMobEnabled(): Boolean {
        return remoteConfig.isAdMobEnabled()
    }

    /**
     * Get a boolean value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The boolean value from remote config, or defaultValue if not found
     */
    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return remoteConfig.getBoolean(key, defaultValue)
    }

    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    fun getString(key: String, defaultValue: String): String {
        return remoteConfig.getString(key, defaultValue)
    }

    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    fun getLong(key: String, defaultValue: Long): Long {
        return remoteConfig.getLong(key, defaultValue)
    }

    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    fun getDouble(key: String, defaultValue: Double): Double {
        return remoteConfig.getDouble(key, defaultValue)
    }
}