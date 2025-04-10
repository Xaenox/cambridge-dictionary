package analytics

import android.content.Context
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.ktx.Firebase
import io.github.aakira.napier.Napier

/**
 * Android implementation of AmplitudeAnalytics for Firebase Analytics.
 */
class FirebaseAnalyticsImpl(private val context: Context) : AmplitudeAnalytics {
    private val TAG = "FirebaseAnalytics"
    private var firebaseAnalytics: FirebaseAnalytics? = null

    override fun initialize(apiKey: String) {
        try {
            // Firebase Analytics doesn't require an API key for initialization
            // It's initialized using the google-services.json file
            firebaseAnalytics = Firebase.analytics
            Napier.d("Firebase Analytics initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase Analytics: ${e.message}", e)
            Napier.e("Failed to initialize Firebase Analytics: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String) {
        try {
            firebaseAnalytics?.logEvent(eventName) {}
            Log.d(TAG, "Event logged: $eventName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName, error: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            firebaseAnalytics?.logEvent(eventName) {
                properties.forEach { (key, value) ->
                    when (value) {
                        is String -> param(key, value)
                        is Int -> param(key, value.toLong())
                        is Long -> param(key, value)
                        is Double -> param(key, value)
                        is Float -> param(key, value.toDouble())
                        is Boolean -> {
                            // Firebase Analytics doesn't support Boolean parameters directly
                            // Convert to String
                            param(key, value.toString())
                        }
                        else -> param(key, value.toString())
                    }
                }
            }
            Log.d(TAG, "Event logged: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName with properties, error: ${e.message}", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            firebaseAnalytics?.setUserId(userId)
            Log.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user ID: $userId, error: ${e.message}", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            properties.forEach { (key, value) ->
                firebaseAnalytics?.setUserProperty(key, value.toString())
            }
            Log.d(TAG, "User properties set: $properties")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user properties, error: ${e.message}", e)
        }
    }

    override fun flush() {
        // Firebase Analytics doesn't have an explicit flush method
        // Events are automatically dispatched based on Firebase's internal policy
        Log.d(TAG, "Firebase Analytics doesn't support explicit flush")
    }
}