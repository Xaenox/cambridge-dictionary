package remoteconfig.domain.usecase

import remoteconfig.data.RemoteConfigDataSource

/**
 * Use case for initializing the remote config system.
 * It follows the Use Case pattern from Clean Architecture.
 */
class InitializeRemoteConfigUseCase(private val dataSource: RemoteConfigDataSource) {
    /**
     * Initialize the remote config system.
     * This should be called early in the app lifecycle.
     */
    operator fun invoke() {
        dataSource.initialize()
    }
}