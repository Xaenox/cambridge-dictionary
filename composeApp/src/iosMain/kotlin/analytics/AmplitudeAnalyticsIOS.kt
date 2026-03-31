package analytics

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import utils.Logger
import utils.safeLaunch

/**
 * iOS implementation of AmplitudeAnalytics using the Amplitude HTTP V2 API.
 *
 * Since the AmplitudeSwift pod cinterop is problematic from Kotlin/Native,
 * this implementation uses Ktor HTTP client to send events directly to
 * the Amplitude HTTP V2 API endpoint.
 *
 * Events are queued in-memory and flushed either explicitly or when the
 * queue reaches 10 events.
 */
class AmplitudeAnalyticsIOS(
    private val deviceIdProvider: DeviceIdProvider
) : AmplitudeAnalytics {
    private val TAG = "AmplitudeAnalytics.iOS"
    private var apiKey: String? = null
    private var userId: String? = null
    private var deviceId: String? = null
    private val eventQueue = mutableListOf<AmplitudeEvent>()
    private val lock = SynchronizedObject()
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val httpClient = HttpClient()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val userProperties = mutableMapOf<String, Any>()

    @Serializable
    private data class AmplitudeEvent(
        val event_type: String,
        val user_id: String? = null,
        val device_id: String? = null,
        val event_properties: Map<String, String>? = null,
        val user_properties: Map<String, String>? = null
    )

    @Serializable
    private data class AmplitudePayload(
        val api_key: String,
        val events: List<AmplitudeEvent>
    )

    override suspend fun initialize(apiKey: String) {
        this.apiKey = apiKey
        this.deviceId = deviceIdProvider.getDeviceId()
        Logger.d(TAG, "Amplitude initialized with device ID: $deviceId")
    }

    override fun logEvent(eventName: String) {
        logEvent(eventName, emptyMap())
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        val event = AmplitudeEvent(
            event_type = eventName,
            user_id = userId,
            device_id = deviceId,
            event_properties = properties.mapValues { it.value.toString() }.takeIf { it.isNotEmpty() }
        )
        synchronized(lock) {
            eventQueue.add(event)
        }
        Logger.d(TAG, "Event queued: $eventName")

        // Auto-flush every 10 events
        if (eventQueue.size >= 10) {
            flush()
        }
    }

    override fun setUserId(userId: String?) {
        this.userId = userId
        Logger.d(TAG, "User ID set: $userId")
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        userProperties.putAll(properties)
        Logger.d(TAG, "User properties set: $properties")
    }

    override fun flush() {
        val key = apiKey ?: return
        val events: List<AmplitudeEvent> = synchronized(lock) {
            if (eventQueue.isEmpty()) return
            val snapshot = eventQueue.toList()
            eventQueue.clear()
            snapshot
        }

        coroutineScope.safeLaunch {
            try {
                val payload = AmplitudePayload(api_key = key, events = events)
                httpClient.post("https://api2.amplitude.com/2/httpapi") {
                    contentType(ContentType.Application.Json)
                    setBody(json.encodeToString(payload))
                }
                Logger.d(TAG, "Flushed ${events.size} events to Amplitude")
            } catch (e: Exception) {
                Logger.e(tag = TAG, message = "Failed to flush events: ${e.message}", throwable = e)
                // Re-queue events on failure
                synchronized(lock) {
                    eventQueue.addAll(0, events)
                }
            }
        }
    }
}
