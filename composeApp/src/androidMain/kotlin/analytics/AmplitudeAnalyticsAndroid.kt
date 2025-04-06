package analytics

import android.content.Context
import android.util.Log

/**
 * Android implementation of AmplitudeAnalytics.
 * 
 * Note: This is a placeholder implementation that logs events to the Android log.
 * In a real implementation, this would use the Amplitude Android SDK.
 */
class AmplitudeAnalyticsAndroid(private val context: Context) : AmplitudeAnalytics {
    private var apiKey: String? = null
    private var userId: String? = null
    private val TAG = "AmplitudeAnalytics"

    override fun initialize(apiKey: String) {
        this.apiKey = apiKey
        Log.d(TAG, "Initialized Amplitude with API key: $apiKey")
    }

    override fun logEvent(eventName: String) {
        Log.d(TAG, "Event: $eventName")
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        Log.d(TAG, "Event: $eventName, Properties: $properties")
    }

    override fun setUserId(userId: String?) {
        this.userId = userId
        Log.d(TAG, "Set user ID: $userId")
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        Log.d(TAG, "Set user properties: $properties")
    }

    override fun flush() {
        Log.d(TAG, "Flush events")
    }
}

/**
 * Android implementation of AmplitudeAnalyticsFactory.
 */
actual object AmplitudeAnalyticsFactory {
    private lateinit var context: Context

    /**
     * Initialize the factory with the Android context.
     * This must be called before create().
     */
    fun init(context: Context) {
        this.context = context
    }

    /**
     * Create an instance of AmplitudeAnalytics for Android.
     */
    actual fun create(): AmplitudeAnalytics {
        if (!::context.isInitialized) {
            throw IllegalStateException("AmplitudeAnalyticsFactory must be initialized with a Context before use")
        }
        return AmplitudeAnalyticsAndroid(context)
    }
}
