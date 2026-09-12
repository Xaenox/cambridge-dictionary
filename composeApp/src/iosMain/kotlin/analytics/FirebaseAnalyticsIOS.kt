package analytics

import bridges.FirebaseAnalyticsBridge
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger

class FirebaseAnalyticsIOS : AnalyticsTracker, KoinComponent {
    private val bridge: FirebaseAnalyticsBridge by inject()
    private val TAG = "FirebaseAnalytics.iOS"

    override suspend fun initialize(apiKey: String) {
        Logger.d(TAG, "Firebase Analytics initialized (via bridge)")
    }

    override fun logEvent(eventName: String) {
        bridge.logEvent(eventName, null)
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        bridge.logEvent(eventName, properties)
    }

    override fun setUserId(userId: String?) {
        bridge.setUserId(userId)
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        properties.forEach { (key, value) ->
            bridge.setUserProperty(key, value.toString())
        }
    }

    override fun flush() {
        // Firebase auto-dispatches
    }
}
