package analytics

import platform.Foundation.NSLog

/**
 * iOS implementation of AmplitudeAnalytics.
 * 
 * Note: This is a placeholder implementation that logs events to the iOS console.
 * In a real implementation, this would use the Amplitude iOS SDK.
 */
class AmplitudeAnalyticsIOS(
    private val deviceIdProvider: DeviceIdProvider
) : AmplitudeAnalytics {
    private var apiKey: String? = null
    private var userId: String? = null
    private var deviceId: String? = null

    override suspend fun initialize(apiKey: String) {
        this.apiKey = apiKey
        this.deviceId = deviceIdProvider.getDeviceId()
        NSLog("Initialized Amplitude with API key: $apiKey and device ID: $deviceId")
    }

    override fun logEvent(eventName: String) {
        NSLog("Event: $eventName")
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        NSLog("Event: $eventName, Properties: $properties")
    }

    override fun setUserId(userId: String?) {
        this.userId = userId
        NSLog("Set user ID: $userId")
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        NSLog("Set user properties: $properties")
    }

    override fun flush() {
        NSLog("Flush events")
    }
}