package remoteconfig.data

/**
 * Data source interface for Remote Configuration.
 * This interface defines the methods for initializing and fetching remote config values.
 * It follows the Data Source pattern from Clean Architecture.
 */
interface RemoteConfigDataSource {
    /**
     * Initialize the remote config system.
     * This should be called early in the app lifecycle.
     */
    fun initialize()

    /**
     * Fetch and activate remote config values.
     * @param callback Called when fetch is complete with success status
     */
    fun fetchAndActivate(callback: (Boolean) -> Unit)

    /**
     * Get a boolean value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The boolean value from remote config, or defaultValue if not found
     */
    fun getBoolean(key: String, defaultValue: Boolean): Boolean

    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    fun getString(key: String, defaultValue: String): String

    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    fun getLong(key: String, defaultValue: Long): Long

    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    fun getDouble(key: String, defaultValue: Double): Double
}