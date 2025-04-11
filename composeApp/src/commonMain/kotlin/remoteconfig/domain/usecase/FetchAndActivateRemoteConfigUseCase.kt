package remoteconfig.domain.usecase

import remoteconfig.data.RemoteConfigDataSource

/**
 * Use case for fetching and activating remote config values.
 * It follows the Use Case pattern from Clean Architecture.
 */
class FetchAndActivateRemoteConfigUseCase(private val dataSource: RemoteConfigDataSource) {
    /**
     * Fetch and activate remote config values.
     * @param callback Called when fetch is complete with success status
     */
    operator fun invoke(callback: (Boolean) -> Unit = {}) {
        dataSource.fetchAndActivate(callback)
    }
}