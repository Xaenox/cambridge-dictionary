package remoteconfig

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import io.github.aakira.napier.Napier
import utils.Logger

/**
 * Android implementation of RemoteConfig using Firebase Remote Config.
 */
class FirebaseRemoteConfigImpl(private val context: Context) : RemoteConfig {
    private val TAG = "FirebaseRemoteConfig"
    private lateinit var firebaseRemoteConfig: FirebaseRemoteConfig

    override fun initialize() {
        try {
            firebaseRemoteConfig = Firebase.remoteConfig

            // Set default values for remote config
            val defaults = mapOf<String, Any>(
                RemoteConfig.KEY_AD_MOB_ENABLED to false,
                RemoteConfig.KEY_HOME_SEARCH_V2_ENABLED to false,
                "force_update_enabled" to false,
                "last_version" to "1.0",
                "min_required_version" to "1.0",
                "update_title" to "Update Required",
                "update_message" to "A new version of the app is available. Please update to continue using the app.",
                "update_button_text" to "Update Now"
            )
            firebaseRemoteConfig.setDefaultsAsync(defaults)

            // Configure settings
            val configSettings = remoteConfigSettings {
                // For development, set a short minimum fetch interval
                // In production, this should be longer (e.g., 3600 seconds)
                minimumFetchIntervalInSeconds = if (isDebugBuild()) 0 else 3600
            }
            firebaseRemoteConfig.setConfigSettingsAsync(configSettings)

            Napier.d("Firebase Remote Config initialized")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Firebase Remote Config: ${e.message}", e)
            Napier.e("Failed to initialize Firebase Remote Config: ${e.message}", e)
        }
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        try {
            firebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val updated = task.result
                        Logger.d(TAG, "Config params updated: $updated")
                        Napier.d("Remote config fetch and activate succeeded")
                        callback(true)
                    } else {
                        Logger.e(TAG, "Failed to fetch remote config", task.exception)
                        Napier.e("Remote config fetch and activate failed", task.exception)
                        callback(false)
                    }
                }
        } catch (e: Exception) {
            Logger.e(TAG, "Error fetching remote config: ${e.message}", e)
            Napier.e("Error fetching remote config: ${e.message}", e)
            callback(false)
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            val value = firebaseRemoteConfig.getBoolean(key)
            // Check if this is Firebase's internal default (false for booleans)
            // and we expected a different default
            if (value == false && defaultValue == true) {
                // Check if this key has any source (activated or default)
                val info = firebaseRemoteConfig.info
                val source = firebaseRemoteConfig.getValue(key).source
                if (source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
                    // This is Firebase's static default, return our intended default
                    defaultValue
                } else {
                    // This came from activated values or our set defaults
                    value
                }
            } else {
                value
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting boolean value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getString(key: String, defaultValue: String): String {
        return try {
            val value = firebaseRemoteConfig.getString(key)
            // Check if this is Firebase's internal default (empty string)
            // and we expected a different default
            if (value.isEmpty() && defaultValue.isNotEmpty()) {
                // Check if this key has any source (activated or default)
                val source = firebaseRemoteConfig.getValue(key).source
                if (source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
                    // This is Firebase's static default, return our intended default
                    defaultValue
                } else {
                    // This came from activated values or our set defaults
                    value
                }
            } else {
                value
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting string value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        return try {
            val value = firebaseRemoteConfig.getLong(key)
            // Check if this is Firebase's internal default (0 for long)
            // and we expected a different default
            if (value == 0L && defaultValue != 0L) {
                // Check if this key has any source (activated or default)
                val source = firebaseRemoteConfig.getValue(key).source
                if (source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
                    // This is Firebase's static default, return our intended default
                    defaultValue
                } else {
                    // This came from activated values or our set defaults
                    value
                }
            } else {
                value
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting long value for key $key: ${e.message}", e)
            Napier.e("Error getting long value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        return try {
            val value = firebaseRemoteConfig.getDouble(key)
            // Check if this is Firebase's internal default (0.0 for double)
            // and we expected a different default
            if (value == 0.0 && defaultValue != 0.0) {
                // Check if this key has any source (activated or default)
                val source = firebaseRemoteConfig.getValue(key).source
                if (source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) {
                    // This is Firebase's static default, return our intended default
                    defaultValue
                } else {
                    // This came from activated values or our set defaults
                    value
                }
            } else {
                value
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting double value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun isAdMobEnabled(): Boolean {
        return getBoolean(RemoteConfig.KEY_AD_MOB_ENABLED, false)
    }

    private fun isDebugBuild(): Boolean {
        return try {
            val applicationInfo = context.applicationInfo
            (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (e: Exception) {
            Logger.e(TAG, "Error checking debug build: ${e.message}", e)
            false
        }
    }
}
