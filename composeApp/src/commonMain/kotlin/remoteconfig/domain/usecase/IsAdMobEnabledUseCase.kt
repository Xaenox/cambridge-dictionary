package remoteconfig.domain.usecase

import remoteconfig.domain.RemoteConfigRepository

/**
 * Use case for checking if ad mob is enabled based on A/B testing.
 * It follows the Use Case pattern from Clean Architecture.
 */
class IsAdMobEnabledUseCase(private val repository: RemoteConfigRepository) {
    /**
     * Check if ad mob is enabled based on A/B testing.
     * @return true if ad mob is enabled, false otherwise
     */
    operator fun invoke(): Boolean {
        return repository.getBoolean(KEY_AD_MOB_ENABLED, false)
    }

    companion object {
        /**
         * Key for the ad_mob_enabled config value.
         */
        const val KEY_AD_MOB_ENABLED = "ad_mob_enabled"
    }
}