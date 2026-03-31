package remoteconfig

import cocoapods.FirebaseRemoteConfig.FIRRemoteConfig
import cocoapods.FirebaseRemoteConfig.FIRRemoteConfigSettings
import cocoapods.FirebaseRemoteConfig.FIRRemoteConfigSource
import utils.Logger

/**
 * iOS implementation of RemoteConfig using Firebase Remote Config SDK.
 */
class IOSRemoteConfigImpl : RemoteConfig {
    private val TAG = "FirebaseRemoteConfig.iOS"
    private val remoteConfig = FIRRemoteConfig.remoteConfig()

    override fun initialize() {
        try {
            // Set default values for remote config
            val defaults = mapOf<Any?, Any>(
                RemoteConfig.KEY_AD_MOB_ENABLED to false,
                "force_update_enabled" to false,
                "last_version" to "1.0",
                "min_required_version" to "1.0",
                "update_title" to "Update Required",
                "update_message" to "A new version of the app is available. Please update to continue using the app.",
                "update_button_text" to "Update Now"
            )
            remoteConfig.setDefaults(defaults)

            // Configure settings
            val settings = FIRRemoteConfigSettings()
            settings.minimumFetchInterval = 3600.0 // 1 hour in production
            remoteConfig.configSettings = settings

            Logger.d(TAG, "Firebase Remote Config initialized")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Remote Config: ${e.message}", e)
        }
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        try {
            remoteConfig.fetchAndActivateWithCompletionHandler { _, error ->
                if (error != null) {
                    Logger.e(TAG, "Fetch failed: ${error.localizedDescription}")
                    callback(false)
                } else {
                    Logger.d(TAG, "Remote config fetched and activated")
                    callback(true)
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error fetching remote config: ${e.message}", e)
            callback(false)
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.boolValue
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting boolean for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getString(key: String, defaultValue: String): String {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.stringValue ?: defaultValue
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting string for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.numberValue?.longValue ?: defaultValue
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting long for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.numberValue?.doubleValue ?: defaultValue
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting double for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun isAdMobEnabled(): Boolean {
        return getBoolean(RemoteConfig.KEY_AD_MOB_ENABLED, false)
    }
}
