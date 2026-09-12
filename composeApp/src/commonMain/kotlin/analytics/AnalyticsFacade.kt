package analytics

import io.github.aakira.napier.Napier
import kotlin.concurrent.Volatile

/**
 * Facade for tracking analytics events to different systems.
 * This class implements the AnalyticsTracker interface and delegates to registered analytics systems.
 *
 * ## Event Buffering
 * Supports event buffering: events logged before [markReady] is called will be queued
 * and automatically sent once [markReady] is invoked. This prevents event loss during
 * app startup when trackers are being initialized asynchronously.
 *
 * ### Usage Pattern
 * 1. Create the facade and inject via DI
 * 2. Register all trackers using [registerTracker]
 * 3. Call [markReady] after all trackers are registered and initialized
 * 4. Events logged before step 3 will be buffered and flushed automatically
 *
 * ### Thread Safety
 * This class uses @Volatile for the ready flag and snapshot-based iteration to minimize
 * race conditions. For optimal thread safety, ensure that [registerTracker] and [markReady]
 * are called from the same thread (typically main/UI thread during app initialization).
 *
 * ### Buffer Limits
 * The buffer has a maximum size of [MAX_PENDING_ACTIONS] to prevent unbounded memory growth.
 * Events exceeding this limit will be dropped with a warning log.
 *
 * @see AnalyticsTracker
 */
class AnalyticsFacade : AnalyticsTracker {

    companion object {
        /**
         * Maximum number of pending actions to buffer before [markReady] is called.
         * Prevents unbounded memory growth if markReady is never called.
         */
        const val MAX_PENDING_ACTIONS = 100
    }

    private val analyticsTrackers = mutableListOf<AnalyticsTracker>()
    private val pendingActions = mutableListOf<PendingAnalyticsAction>()

    @Volatile
    private var isReady = false

    private sealed class PendingAnalyticsAction {
        data class Event(val name: String) : PendingAnalyticsAction()
        data class EventWithProperties(val name: String, val properties: Map<String, Any>) : PendingAnalyticsAction()
        data class SetUserId(val userId: String?) : PendingAnalyticsAction()
        data class SetUserProperties(val properties: Map<String, Any>) : PendingAnalyticsAction()
    }

    /**
     * Register an analytics tracker.
     *
     * **Note:** Trackers registered after [markReady] has been called will NOT receive
     * previously buffered events. Ensure all trackers are registered before calling [markReady].
     *
     * @param tracker The tracker to register
     */
    fun registerTracker(tracker: AnalyticsTracker) {
        analyticsTrackers.add(tracker)
        Napier.d("Registered analytics tracker: ${tracker::class.simpleName}, total trackers: ${analyticsTrackers.size}")
    }

    /**
     * Mark the facade as ready and flush all pending actions to all registered trackers.
     *
     * Call this method after all trackers have been registered and initialized.
     * This method is idempotent - subsequent calls will be ignored with a warning.
     *
     * Events logged after this call will be sent directly to trackers without buffering.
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
            bufferAction(PendingAnalyticsAction.Event(eventName), "event: $eventName")
            return
        }

        // Create snapshot to avoid ConcurrentModificationException
        val trackers = analyticsTrackers.toList()
        trackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        if (!isReady) {
            bufferAction(PendingAnalyticsAction.EventWithProperties(eventName, properties), "event with properties: $eventName")
            return
        }

        val trackers = analyticsTrackers.toList()
        trackers.forEach { tracker ->
            try {
                tracker.logEvent(eventName, properties)
            } catch (e: Exception) {
                Napier.e("Failed to log event: $eventName with properties to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserId(userId: String?) {
        if (!isReady) {
            bufferAction(PendingAnalyticsAction.SetUserId(userId), "setUserId: $userId")
            return
        }

        val trackers = analyticsTrackers.toList()
        trackers.forEach { tracker ->
            try {
                tracker.setUserId(userId)
            } catch (e: Exception) {
                Napier.e("Failed to set user ID: $userId to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        if (!isReady) {
            bufferAction(PendingAnalyticsAction.SetUserProperties(properties), "setUserProperties")
            return
        }

        val trackers = analyticsTrackers.toList()
        trackers.forEach { tracker ->
            try {
                tracker.setUserProperties(properties)
            } catch (e: Exception) {
                Napier.e("Failed to set user properties to tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    override fun flush() {
        val trackers = analyticsTrackers.toList()
        trackers.forEach { tracker ->
            try {
                tracker.flush()
            } catch (e: Exception) {
                Napier.e("Failed to flush tracker: ${tracker::class.simpleName}, error: ${e.message}", e)
            }
        }
    }

    /**
     * Buffer an action for later execution.
     * Respects [MAX_PENDING_ACTIONS] limit to prevent unbounded memory growth.
     */
    private fun bufferAction(action: PendingAnalyticsAction, description: String) {
        if (pendingActions.size >= MAX_PENDING_ACTIONS) {
            Napier.w("Analytics buffer full ($MAX_PENDING_ACTIONS), dropping $description")
            return
        }
        Napier.d("Analytics not ready, buffering $description")
        pendingActions.add(action)
    }

    /**
     * Flush all pending analytics actions that were buffered before [markReady] was called.
     * Called automatically when [markReady] is invoked.
     *
     * Uses snapshot-based iteration to minimize race condition window.
     */
    private fun flushPendingActions() {
        if (pendingActions.isEmpty()) {
            Napier.d("No pending analytics actions to flush")
            return
        }

        // Take a snapshot and clear to minimize race condition window
        val actionsToFlush = pendingActions.toList()
        pendingActions.clear()

        Napier.i("Flushing ${actionsToFlush.size} pending analytics actions")

        actionsToFlush.forEach { action ->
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

        Napier.i("Finished flushing pending analytics actions")
    }
}
