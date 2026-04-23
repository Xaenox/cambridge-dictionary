package remoteconfig

import remoteconfig.domain.usecase.*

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
        fetchAndActivateRemoteConfigUseCase(callback)
    }

    /**
     * Check if ad mob is enabled based on A/B testing.
     * @return true if ad mob is enabled, false otherwise
     */
    fun isAdMobEnabled(): Boolean {
        return isAdMobEnabledUseCase()
    }

    /**
     * Check if the Home/Search V2 UI A/B variant is enabled for this user.
     * Returns false by default (V1 control) until Remote Config is activated.
     */
    fun isHomeSearchV2Enabled(): Boolean {
        return getBooleanConfigUseCase(RemoteConfig.KEY_HOME_SEARCH_V2_ENABLED, false)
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
}