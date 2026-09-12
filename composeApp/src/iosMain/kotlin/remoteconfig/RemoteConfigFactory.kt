package remoteconfig

import org.koin.core.component.KoinComponent

/**
 * iOS implementation of RemoteConfigFactory.
 */
actual object RemoteConfigFactory : KoinComponent {
    private val remoteConfig: RemoteConfig by lazy { IOSRemoteConfigImpl() }

    /**
     * Get the iOS-specific RemoteConfig implementation.
     * @return RemoteConfig implementation for iOS
     */
    actual fun getRemoteConfig(): RemoteConfig = remoteConfig
}