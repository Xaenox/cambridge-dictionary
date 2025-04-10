package analytics

/**
 * Interface for Amplitude analytics adapter.
 * This interface defines the methods that both Android and iOS implementations will need to implement.
 * Extends the AnalyticsTracker interface to ensure compatibility with the analytics facade.
 */
interface AmplitudeAnalytics : AnalyticsTracker {
    /**
     * Initialize the Amplitude SDK with the provided API key.
     * @param apiKey The Amplitude API key
     */
    override fun initialize(apiKey: String)

    /**
     * Log an event with the provided name.
     * @param eventName The name of the event to log
     */
    override fun logEvent(eventName: String)

    /**
     * Log an event with the provided name and properties.
     * @param eventName The name of the event to log
     * @param properties Map of event properties
     */
    override fun logEvent(eventName: String, properties: Map<String, Any>)

    /**
     * Set user ID for the current user.
     * @param userId The user ID to set
     */
    override fun setUserId(userId: String?)

    /**
     * Set user properties for the current user.
     * @param properties Map of user properties
     */
    override fun setUserProperties(properties: Map<String, Any>)

    /**
     * Flush events to the server immediately.
     */
    override fun flush()
}

/**
 * Factory for creating AmplitudeAnalytics instances.
 */
expect object AmplitudeAnalyticsFactory {
    /**
     * Create an instance of AmplitudeAnalytics.
     * @return An instance of AmplitudeAnalytics
     */
    fun create(): AmplitudeAnalytics
}
