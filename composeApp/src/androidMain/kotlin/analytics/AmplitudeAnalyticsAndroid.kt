package analytics

import android.content.Context
import android.util.Log
import com.amplitude.android.Amplitude
import com.amplitude.android.AutocaptureOption
import com.amplitude.android.Configuration
import com.amplitude.android.DefaultTrackingOptions
import io.github.aakira.napier.Napier

/**
 * Android implementation of AmplitudeAnalytics using the Amplitude Android SDK.
 */
class AmplitudeAnalyticsAndroid(private val context: Context) : AmplitudeAnalytics {
    private val TAG = "AmplitudeAnalytics"
    private var amplitude: Amplitude? = null

    override fun initialize(apiKey: String) {
        try {
            val configuration = Configuration(
                apiKey = apiKey,
                context = context,
                autocapture = setOf(
                    AutocaptureOption.SCREEN_VIEWS,
                    AutocaptureOption.APP_LIFECYCLES,
                    AutocaptureOption.SESSIONS,
                    )
            )

            amplitude = Amplitude(configuration)
            Log.d(TAG, "Initialized Amplitude with API key: $apiKey")
            Napier.d("Amplitude SDK initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Amplitude: ${e.message}", e)
            Napier.e("Failed to initialize Amplitude: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String) {
        try {
            amplitude?.track(eventName)
            Log.d(TAG, "Event logged: $eventName")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName, error: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            amplitude?.track(eventName, properties)
            Log.d(TAG, "Event logged: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log event: $eventName with properties, error: ${e.message}", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            amplitude?.setUserId(userId)
            Log.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user ID: $userId, error: ${e.message}", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            amplitude?.identify(properties)
            Log.d(TAG, "User properties set: $properties")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set user properties, error: ${e.message}", e)
        }
    }

    override fun flush() {
        try {
            amplitude?.flush()
            Log.d(TAG, "Events flushed")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to flush events, error: ${e.message}", e)
        }
    }
}