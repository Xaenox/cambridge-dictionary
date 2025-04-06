package analytics

import platform.Foundation.NSLog

/**
 * iOS implementation of AmplitudeAnalytics.
 * 
 * Note: This is a placeholder implementation that logs events to the iOS console.
 * In a real implementation, this would use the Amplitude iOS SDK.
 */
class AmplitudeAnalyticsIOS : AmplitudeAnalytics {
    private var apiKey: String? = null
    private var userId: String? = null

    override fun initialize(apiKey: String) {
        this.apiKey = apiKey
        NSLog("Initialized Amplitude with API key: $apiKey")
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

/**
 * iOS implementation of AmplitudeAnalyticsFactory.
 */
actual object AmplitudeAnalyticsFactory {
    /**
     * Create an instance of AmplitudeAnalytics for iOS.
     */
    actual fun create(): AmplitudeAnalytics {
        return AmplitudeAnalyticsIOS()
    }
}