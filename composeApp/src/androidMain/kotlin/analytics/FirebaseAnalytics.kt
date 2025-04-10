package analytics

import android.content.Context
import android.util.Log
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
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
            firebaseAnalytics?.logEvent(eventName, null)
            Log.d(TAG, "Event logged: $eventName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName, error: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            val bundle = createBundle(properties)
            firebaseAnalytics?.logEvent(eventName, bundle)
            Log.d(TAG, "Event logged: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName with properties, error: ${e.message}", e)
        }
    }

    private fun createBundle(properties: Map<String, Any>): Bundle {
        val bundle = Bundle()
        properties.forEach { (key, value) ->
            when (value) {
                is String -> bundle.putString(key, value)
                is Int -> bundle.putLong(key, value.toLong())
                is Long -> bundle.putLong(key, value)
                is Double -> bundle.putDouble(key, value)
                is Float -> bundle.putDouble(key, value.toDouble())
                is Boolean -> {
                    // Firebase Analytics doesn't support Boolean parameters directly
                    // Convert to String
                    bundle.putString(key, value.toString())
                }
                else -> bundle.putString(key, value.toString())
            }
        }
        return bundle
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
