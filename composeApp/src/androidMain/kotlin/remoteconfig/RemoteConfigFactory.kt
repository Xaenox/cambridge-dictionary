package remoteconfig

import android.content.Context
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Android implementation of RemoteConfigFactory.
 */
actual object RemoteConfigFactory : KoinComponent {
    private val context: Context by inject()
    @get:JvmName("getMRemoteConfig")
    private val remoteConfig: RemoteConfig by lazy { FirebaseRemoteConfigImpl(context) }

    /**
     * Get the Android-specific RemoteConfig implementation.
     * @return RemoteConfig implementation for Android
     */
    actual fun getRemoteConfig(): RemoteConfig = remoteConfig
}