package remoteconfig

import android.content.Context
import android.util.Log
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import io.github.aakira.napier.Napier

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
                RemoteConfig.KEY_AD_MOB_ENABLED to false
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
            Log.e(TAG, "Failed to initialize Firebase Remote Config: ${e.message}", e)
            Napier.e("Failed to initialize Firebase Remote Config: ${e.message}", e)
        }
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        try {
            firebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val updated = task.result
                        Log.d(TAG, "Config params updated: $updated")
                        Napier.d("Remote config fetch and activate succeeded")
                        callback(true)
                    } else {
                        Log.e(TAG, "Failed to fetch remote config", task.exception)
                        Napier.e("Remote config fetch and activate failed", task.exception)
                        callback(false)
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching remote config: ${e.message}", e)
            Napier.e("Error fetching remote config: ${e.message}", e)
            callback(false)
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            firebaseRemoteConfig.getBoolean(key)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting boolean value for key $key: ${e.message}", e)
            Napier.e("Error getting boolean value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getString(key: String, defaultValue: String): String {
        return try {
            firebaseRemoteConfig.getString(key)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting string value for key $key: ${e.message}", e)
            Napier.e("Error getting string value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        return try {
            firebaseRemoteConfig.getLong(key)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting long value for key $key: ${e.message}", e)
            Napier.e("Error getting long value for key $key: ${e.message}", e)
            defaultValue
        }
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        return try {
            firebaseRemoteConfig.getDouble(key)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting double value for key $key: ${e.message}", e)
            Napier.e("Error getting double value for key $key: ${e.message}", e)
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
            Log.e(TAG, "Error checking debug build: ${e.message}", e)
            false
        }
    }
}
