package remoteconfig

import bridges.FirebaseRemoteConfigBridge
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger

class IOSRemoteConfigImpl : RemoteConfig, KoinComponent {
    private val bridge: FirebaseRemoteConfigBridge by inject()
    private val TAG = "FirebaseRemoteConfig.iOS"

    override fun initialize() {
        val defaults = mapOf<String, Any>(
            RemoteConfig.KEY_AD_MOB_ENABLED to false,
            RemoteConfig.KEY_HOME_SEARCH_V2_ENABLED to false,
            "force_update_enabled" to false,
            "last_version" to "1.0",
            "min_required_version" to "1.0",
            "update_title" to "Update Required",
            "update_message" to "A new version of the app is available.",
            "update_button_text" to "Update Now"
        )
        bridge.initialize(defaults)
        Logger.d(TAG, "Remote Config initialized via bridge")
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        bridge.fetchAndActivate(callback)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = bridge.getBoolean(key, defaultValue)
    override fun getString(key: String, defaultValue: String): String = bridge.getString(key, defaultValue)
    override fun getLong(key: String, defaultValue: Long): Long = bridge.getLong(key, defaultValue)
    override fun getDouble(key: String, defaultValue: Double): Double = bridge.getDouble(key, defaultValue)
    override fun isAdMobEnabled(): Boolean = getBoolean(RemoteConfig.KEY_AD_MOB_ENABLED, false)
}
