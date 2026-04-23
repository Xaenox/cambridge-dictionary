package remoteconfig

/**
 * Interface for Remote Configuration.
 * This interface defines the methods that all remote config implementations must implement.
 */
interface RemoteConfig {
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

    /**
     * Check if ad mob is enabled based on A/B testing.
     * @return true if ad mob is enabled, false otherwise
     */
    fun isAdMobEnabled(): Boolean

    /**
     * Check if the Home/Search V2 UI (focused search layout with paste-from-clipboard
     * and recent-searches chips) is enabled for this user. Used as the A/B toggle
     * between V1 (control) and V2 (treatment) home/search experiences.
     */
    fun isHomeSearchV2Enabled(): Boolean = getBoolean(KEY_HOME_SEARCH_V2_ENABLED, false)

    companion object {
        /**
         * Key for the ad_mob_enabled config value.
         */
        const val KEY_AD_MOB_ENABLED = "ad_mob_enabled"

        /**
         * Key for the Home/Search V2 UI A/B flag.
         */
        const val KEY_HOME_SEARCH_V2_ENABLED = "home_search_v2_enabled"
    }
}
