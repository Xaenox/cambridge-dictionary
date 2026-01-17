package analytics

import io.github.aakira.napier.Napier

/**
 * Facade for tracking analytics events to different systems.
 * This class implements the AnalyticsTracker interface and delegates to registered analytics systems.
 *
 * Supports event buffering: events logged before trackers are registered will be queued
 * and automatically sent once the first tracker is registered.
 */
class AnalyticsFacade : AnalyticsTracker {
    private val analyticsTrackers = mutableListOf<AnalyticsTracker>()
    private val pendingEvents = mutableListOf<PendingAnalyticsAction>()
    private var isReady = false

    private sealed class PendingAnalyticsAction {
        data class Event(val name: String) : PendingAnalyticsAction()
        data class EventWithProperties(val name: String, val properties: Map<String, Any>) : PendingAnalyticsAction()
        data class SetUserId(val userId: String?) : PendingAnalyticsAction()
        data class SetUserProperties(val properties: Map<String, Any>) : PendingAnalyticsAction()
    }

    /**
     * Register an analytics tracker.
     * Note: Call [markReady] after all trackers are registered to flush pending events.
     * @param tracker The tracker to register
     */
    fun registerTracker(tracker: AnalyticsTracker) {
        analyticsTrackers.add(tracker)
        Napier.d("Registered analytics tracker: ${tracker::class.simpleName}, total trackers: ${analyticsTrackers.size}")
    }

    /**
     * Mark the facade as ready and flush all pending events to all registered trackers.
     * Call this method after all trackers have been registered and initialized.
     */
    fun markReady() {
        if (isReady) {
            Napier.w("AnalyticsFacade.markReady() called but already ready")
            return
        }

        if (analyticsTrackers.isEmpty()) {
            Napier.w("AnalyticsFacade.markReady() called but no trackers registered")
        }

        isReady = true
        Napier.i("AnalyticsFacade marked as ready with ${analyticsTrackers.size} trackers")
        flushPendingActions()
    }

    /**
     * Unregister an analytics tracker.
     * @param tracker The tracker to unregister
     */
    fun unregisterTracker(tracker: AnalyticsTracker) {
        analyticsTrackers.remove(tracker)
        Napier.d("Unregistered analytics tracker: ${tracker::class.simpleName}")
    }

    override suspend fun initialize(apiKey: String) {
        /* no-op */
    }

    override fun logEvent(eventName: String) {
        if (!isReady) {
            Napier.w("Analytics not ready, buffering event: $eventName")
            pendingEvents.add(PendingAnalyticsAction.Event(eventName))
            return
        }

        analyticsTrackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        if (!isReady) {
            Napier.w("Analytics not ready, buffering event with properties: $eventName")
            pendingEvents.add(PendingAnalyticsAction.EventWithProperties(eventName, properties))
            return
        }

        analyticsTrackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName, properties)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName with properties to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserId(userId: String?) {
        if (!isReady) {
            Napier.w("Analytics not ready, buffering setUserId: $userId")
            pendingEvents.add(PendingAnalyticsAction.SetUserId(userId))
            return
        }

        analyticsTrackers.forEach { tracker ->
            try {
                tracker.setUserId(userId)
            } catch (e: Exception) {
                Napier.e("Failed to set user ID: $userId to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        if (!isReady) {
            Napier.w("Analytics not ready, buffering setUserProperties")
            pendingEvents.add(PendingAnalyticsAction.SetUserProperties(properties))
            return
        }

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

    /**
     * Flush all pending analytics actions that were buffered before trackers were registered.
     * Called automatically when the first tracker is registered.
     */
    private fun flushPendingActions() {
        if (pendingEvents.isEmpty()) {
            Napier.d("No pending analytics actions to flush")
            return
        }

        Napier.i("Flushing ${pendingEvents.size} pending analytics actions")

        pendingEvents.forEach { action ->
            when (action) {
                is PendingAnalyticsAction.Event -> {
                    Napier.d("Flushing buffered event: ${action.name}")
                    logEvent(action.name)
                }
                is PendingAnalyticsAction.EventWithProperties -> {
                    Napier.d("Flushing buffered event with properties: ${action.name}")
                    logEvent(action.name, action.properties)
                }
                is PendingAnalyticsAction.SetUserId -> {
                    Napier.d("Flushing buffered setUserId: ${action.userId}")
                    setUserId(action.userId)
                }
                is PendingAnalyticsAction.SetUserProperties -> {
                    Napier.d("Flushing buffered setUserProperties")
                    setUserProperties(action.properties)
                }
            }
        }

        pendingEvents.clear()
        Napier.i("Finished flushing pending analytics actions")
    }
}
