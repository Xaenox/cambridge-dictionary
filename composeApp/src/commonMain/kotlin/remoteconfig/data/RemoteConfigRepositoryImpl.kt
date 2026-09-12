package remoteconfig.data

import remoteconfig.domain.RemoteConfigRepository

/**
 * Implementation of RemoteConfigRepository that uses RemoteConfigDataSource to access remote config values.
 * It follows the Repository pattern from Clean Architecture.
 */
class RemoteConfigRepositoryImpl(private val dataSource: RemoteConfigDataSource) : RemoteConfigRepository {
    /**
     * Get a boolean value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The boolean value from remote config, or defaultValue if not found
     */
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return dataSource.getBoolean(key, defaultValue)
    }

    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    override fun getString(key: String, defaultValue: String): String {
        return dataSource.getString(key, defaultValue)
    }

    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    override fun getLong(key: String, defaultValue: Long): Long {
        return dataSource.getLong(key, defaultValue)
    }

    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    override fun getDouble(key: String, defaultValue: Double): Double {
        return dataSource.getDouble(key, defaultValue)
    }
}