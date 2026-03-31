package analytics

import cocoapods.FirebaseAnalytics.FIRAnalytics
import utils.Logger

/**
 * iOS implementation of AnalyticsTracker for Firebase Analytics.
 *
 * Firebase Analytics is auto-initialized via GoogleService-Info.plist,
 * so no explicit initialization with an API key is needed.
 */
class FirebaseAnalyticsIOS : AnalyticsTracker {
    private val TAG = "FirebaseAnalytics.iOS"

    override suspend fun initialize(apiKey: String) {
        // Firebase Analytics is auto-initialized via GoogleService-Info.plist
        Logger.d(TAG, "Firebase Analytics initialized")
    }

    override fun logEvent(eventName: String) {
        try {
            FIRAnalytics.logEventWithName(eventName, parameters = null)
            Logger.d(TAG, "Event logged: $eventName")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName, error: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            @Suppress("UNCHECKED_CAST")
            FIRAnalytics.logEventWithName(eventName, parameters = properties as Map<Any?, *>)
            Logger.d(TAG, "Event logged: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName with properties, error: ${e.message}", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            FIRAnalytics.setUserID(userId)
            Logger.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user ID: $userId, error: ${e.message}", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            properties.forEach { (key, value) ->
                FIRAnalytics.setUserPropertyString(value.toString(), forName = key)
            }
            Logger.d(TAG, "User properties set: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user properties, error: ${e.message}", e)
        }
    }

    override fun flush() {
        // Firebase Analytics auto-dispatches events
        Logger.d(TAG, "Firebase Analytics doesn't support explicit flush")
    }
}
