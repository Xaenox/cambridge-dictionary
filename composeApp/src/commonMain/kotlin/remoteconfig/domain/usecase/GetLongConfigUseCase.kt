package remoteconfig.domain.usecase

import remoteconfig.domain.RemoteConfigRepository

/**
 * Use case for getting a long value from remote config.
 * It follows the Use Case pattern from Clean Architecture.
 */
class GetLongConfigUseCase(private val repository: RemoteConfigRepository) {
    /**
     * Get a long value from remote config.
     * @param key The key for the config value
     * @param defaultValue The default value to return if the key is not found
     * @return The long value from remote config, or defaultValue if not found
     */
    operator fun invoke(key: String, defaultValue: Long): Long {
        return repository.getLong(key, defaultValue)
    }
}