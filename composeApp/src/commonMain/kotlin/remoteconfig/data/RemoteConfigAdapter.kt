package remoteconfig.data

import remoteconfig.RemoteConfig

/**
 * Adapter for the RemoteConfig interface to make it compatible with the RemoteConfigDataSource interface.
 * This allows us to reuse the existing platform-specific implementations.
 * It follows the Adapter pattern.
 */
class RemoteConfigAdapter(private val remoteConfig: RemoteConfig) : RemoteConfigDataSource {
    /**
     * Initialize the remote config system.
     * This should be called early in the app lifecycle.
     */
    override fun initialize() {
        remoteConfig.initialize()
    }

    /**
     * Fetch and activate remote config values.
     * @param callback Called when fetch is complete with success status
     */
    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        remoteConfig.fetchAndActivate(callback)
    }

    /**
     * Get a boolean value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The boolean value from remote config, or defaultValue if not found
     */
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return remoteConfig.getBoolean(key, defaultValue)
    }

    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    override fun getString(key: String, defaultValue: String): String {
        return remoteConfig.getString(key, defaultValue)
    }

    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    override fun getLong(key: String, defaultValue: Long): Long {
        return remoteConfig.getLong(key, defaultValue)
    }

    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    override fun getDouble(key: String, defaultValue: Double): Double {
        return remoteConfig.getDouble(key, defaultValue)
    }
}