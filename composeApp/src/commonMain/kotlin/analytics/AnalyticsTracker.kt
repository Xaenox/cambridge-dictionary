package analytics

import org.koin.core.qualifier.Qualifier

data object ComposedAnalyticsTrackerQualifier: Qualifier {
    override val value: String = "ComposedAnalyticsTracker"
}

/**
 * Interface for tracking analytics events.
 * This interface defines the methods that all analytics trackers must implement.
 */
interface AnalyticsTracker: UserIdConsumer {
    /**
     * Initialize the analytics tracker with the provided API key.
     * @param apiKey The API key for the analytics system
     */
    suspend fun initialize(apiKey: String)

    /**
     * Log an event with the provided name.
     * @param eventName The name of the event to log
     */
    fun logEvent(eventName: String)

    /**
     * Log an event with the provided name and properties.
     * @param eventName The name of the event to log
     * @param properties Map of event properties
     */
    fun logEvent(eventName: String, properties: Map<String, Any>)

    /**
     * Set user properties for the current user.
     * @param properties Map of user properties
     */
    fun setUserProperties(properties: Map<String, Any>)

    /**
     * Flush events to the server immediately.
     */
    fun flush()
}