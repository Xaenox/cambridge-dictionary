package analytics

import android.content.Context
import com.amplitude.android.Amplitude
import com.amplitude.android.AutocaptureOption
import com.amplitude.android.Configuration
import com.amplitude.core.ServerZone
import utils.Logger

/**
 * Android implementation of AmplitudeAnalytics using the Amplitude Android SDK.
 */
class AmplitudeAnalyticsAndroid(private val context: Context) : AmplitudeAnalytics {
    private val TAG = "AmplitudeAnalytics"
    private var amplitude: Amplitude? = null

    override suspend fun initialize(apiKey: String) {
        try {
            val configuration = Configuration(
                apiKey = apiKey,
                context = context,
                autocapture = setOf(
                    AutocaptureOption.SCREEN_VIEWS,
                    AutocaptureOption.APP_LIFECYCLES,
                    AutocaptureOption.SESSIONS,
                    ),
                serverZone = ServerZone.EU,
                // Enable privacy-compliant device ID strategies
                useAdvertisingIdForDeviceId = true,
                useAppSetIdForDeviceId = true
            )

            amplitude = Amplitude(configuration)
            
            Logger.d(TAG, "Initialized Amplitude with API key: $apiKey, device ID will be managed automatically")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Amplitude: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String) {
        try {
            amplitude?.track(eventName)
            Logger.d(TAG, "Event logged: $eventName")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName, error: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            amplitude?.track(eventName, properties)
            Logger.d(TAG, "Event logged: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName with properties, error: ${e.message}", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            amplitude?.setUserId(userId)
            Logger.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user ID: $userId, error: ${e.message}", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            amplitude?.identify(properties)
            Logger.d(TAG, "User properties set: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user properties, error: ${e.message}", e)
        }
    }

    override fun flush() {
        try {
            amplitude?.flush()
            Logger.d(TAG, "Events flushed")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to flush events, error: ${e.message}", e)
        }
    }
}