package remoteconfig.domain.usecase

import remoteconfig.domain.RemoteConfigRepository

/**
 * Use case for getting a string value from remote config.
 * It follows the Use Case pattern from Clean Architecture.
 */
class GetStringConfigUseCase(private val repository: RemoteConfigRepository) {
    /**
     * Get a string value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The string value from remote config, or defaultValue if not found
     */
    operator fun invoke(key: String, defaultValue: String): String {
        return repository.getString(key, defaultValue)
    }
}