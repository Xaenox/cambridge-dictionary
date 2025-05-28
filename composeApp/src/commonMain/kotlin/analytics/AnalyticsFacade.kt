package analytics

import io.github.aakira.napier.Napier

/**
 * Facade for tracking analytics events to different systems.
 * This class implements the AnalyticsTracker interface and delegates to registered analytics systems.
 */
class AnalyticsFacade : AnalyticsTracker {
    private val analyticsTrackers = mutableListOf<AnalyticsTracker>()

    /**
     * Register an analytics tracker.
     * @param tracker The tracker to register
     */
    fun registerTracker(tracker: AnalyticsTracker) {
        analyticsTrackers.add(tracker)
        Napier.d("Registered analytics tracker: ${tracker::class.simpleName}")
    }

    /**
     * Unregister an analytics tracker.
     * @param tracker The tracker to unregister
     */
    fun unregisterTracker(tracker: AnalyticsTracker) {
        analyticsTrackers.remove(tracker)
        Napier.d("Unregistered analytics tracker: ${tracker::class.simpleName}")
    }

    override fun initialize(apiKey: String) {
//        analyticsTrackers.forEach { tracker ->
//            try {
//                tracker.initialize(apiKey)
//            } catch (e: Exception) {
//                Napier.e("Failed to initialize tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
//            }
//        }
    }

    override fun logEvent(eventName: String) {
        analyticsTrackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        analyticsTrackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName, properties)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName with properties to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserId(userId: String?) {
        analyticsTrackers.forEach { tracker ->
            try {
                tracker.setUserId(userId)
            } catch (e: Exception) {
                Napier.e("Failed to set user ID: $userId to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        analyticsTrackers.forEach { tracker ->
            try {
                tracker.setUserProperties(properties)
            } catch (e: Exception) {
                Napier.e("Failed to set user properties to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun flush() {
        analyticsTrackers.forEach { tracker ->
            try {
                tracker.flush()
            } catch (e: Exception) {
                Napier.e("Failed to flush tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    // No longer need the singleton pattern as Koin will manage the instance
}
