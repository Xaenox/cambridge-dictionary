package remoteconfig

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Factory for creating RemoteConfig instances.
 * This allows common code to access platform-specific implementations.
 */
expect object RemoteConfigFactory {
    /**
     * Get the platform-specific RemoteConfig implementation.
     * @return RemoteConfig implementation for the current platform
     */
    fun getRemoteConfig(): RemoteConfig
}