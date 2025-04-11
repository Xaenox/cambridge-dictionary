package remoteconfig.domain.usecase

import remoteconfig.domain.RemoteConfigRepository

/**
 * Use case for getting a double value from remote config.
 * It follows the Use Case pattern from Clean Architecture.
 */
class GetDoubleConfigUseCase(private val repository: RemoteConfigRepository) {
    /**
     * Get a double value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The double value from remote config, or defaultValue if not found
     */
    operator fun invoke(key: String, defaultValue: Double): Double {
        return repository.getDouble(key, defaultValue)
    }
}