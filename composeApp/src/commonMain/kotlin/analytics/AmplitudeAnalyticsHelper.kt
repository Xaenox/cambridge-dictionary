package analytics

import io.github.aakira.napier.Napier

/**
 * Helper class for Amplitude analytics.
 * Provides a convenient way to access the Amplitude adapter from shared code.
 */
object AmplitudeAnalyticsHelper {
    private var instance: AmplitudeAnalytics? = null

    /**
     * Initialize the Amplitude analytics with the provided API key.
     * This should be called early in the application lifecycle.
     *
     * @param apiKey The Amplitude API key
     */
    fun initialize(apiKey: String) {
        if (instance == null) {
            try {
                instance = AmplitudeAnalyticsFactory.create()
                instance?.initialize(apiKey)
                Napier.d("Amplitude analytics initialized with API key: $apiKey")
            } catch (e: Exception) {
                Napier.e("Failed to initialize Amplitude analytics: ${e.message}", e)
            }
        } else {
            Napier.w("Amplitude analytics already initialized")
        }
    }

    /**
     * Log an event with the provided name.
     *
     * @param eventName The name of the event to log
     */
    fun logEvent(eventName: String) {
        instance?.logEvent(eventName) ?: run {
            Napier.w("Amplitude analytics not initialized. Event not logged: $eventName")
        }
    }

    /**
     * Log an event with the provided name and properties.
     *
     * @param eventName The name of the event to log
     * @param properties Map of event properties
     */
    fun logEvent(eventName: String, properties: Map<String, Any>) {
        instance?.logEvent(eventName, properties) ?: run {
            Napier.w("Amplitude analytics not initialized. Event not logged: $eventName, properties: $properties")
        }
    }

    /**
     * Set user ID for the current user.
     *
     * @param userId The user ID to set
     */
    fun setUserId(userId: String?) {
        instance?.setUserId(userId) ?: run {
            Napier.w("Amplitude analytics not initialized. User ID not set: $userId")
        }
    }

    /**
     * Set user properties for the current user.
     *
     * @param properties Map of user properties
     */
    fun setUserProperties(properties: Map<String, Any>) {
        instance?.setUserProperties(properties) ?: run {
            Napier.w("Amplitude analytics not initialized. User properties not set: $properties")
        }
    }

    /**
     * Flush events to the server immediately.
     */
    fun flush() {
        instance?.flush() ?: run {
            Napier.w("Amplitude analytics not initialized. Events not flushed.")
        }
    }
}