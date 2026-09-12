package analytics

import android.content.Context
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import io.github.aakira.napier.Napier

/**
 * Android implementation of AppsFlyer analytics.
 * Handles conversion tracking and attribution for Facebook ads.
 */
class AppsFlyerAnalyticsAndroid(
    private val context: Context
) : AnalyticsTracker {
    private val appsFlyerLib = AppsFlyerLib.getInstance()
    
    private val conversionListener = object : AppsFlyerConversionListener {
        override fun onConversionDataSuccess(conversionData: MutableMap<String, Any>?) {
            conversionData?.let { data ->
                Napier.d("AppsFlyer conversion data received: $data")
                
                // Handle conversion data for Facebook campaigns
                val source = data["media_source"] as? String
                val campaign = data["campaign"] as? String
                val adSet = data["adset"] as? String
                val ad = data["ad"] as? String
                
                if (source == "facebook" || source == "facebookads") {
                    Napier.i("Facebook attribution detected - Source: $source, Campaign: $campaign")
                    
                    // Log attribution event
                    logEvent("af_attribution", mapOf(
                        "media_source" to (source ?: ""),
                        "campaign" to (campaign ?: ""),
                        "adset" to (adSet ?: ""),
                        "ad" to (ad ?: "")
                    ))
                }
            }
        }

        override fun onConversionDataFail(error: String?) {
            Napier.e("AppsFlyer conversion data failed: $error")
        }

        override fun onAppOpenAttribution(attributionData: MutableMap<String, String>?) {
            attributionData?.let { data ->
                Napier.d("AppsFlyer app open attribution: $data")
            }
        }

        override fun onAttributionFailure(error: String?) {
            Napier.e("AppsFlyer attribution failed: $error")
        }
    }

    override suspend fun initialize(apiKey: String) {
        try {
            appsFlyerLib.init(apiKey, conversionListener, context)
            appsFlyerLib.start(context)
            
            // Enable debug mode for development (disable in production)
            appsFlyerLib.setDebugLog(true)
            
            Napier.i("AppsFlyer initialized successfully with API key: ${apiKey.take(4)}...")
        } catch (e: Exception) {
            Napier.e("Failed to initialize AppsFlyer: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String) {
        logEvent(eventName, emptyMap())
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            val eventValues = properties.toMap()
            appsFlyerLib.logEvent(context, eventName, eventValues)
            Napier.d("AppsFlyer event logged: $eventName with properties: $properties")
        } catch (e: Exception) {
            Napier.e("Failed to log AppsFlyer event $eventName: ${e.message}", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            if (userId != null) {
                appsFlyerLib.setCustomerUserId(userId)
                Napier.d("AppsFlyer user ID set: $userId")
            } else {
                // Clear user ID by setting to empty string
                appsFlyerLib.setCustomerUserId("")
                Napier.d("AppsFlyer user ID cleared")
            }
        } catch (e: Exception) {
            Napier.e("Failed to set AppsFlyer user ID: ${e.message}", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            // AppsFlyer doesn't have direct user properties, but we can log them as custom events
            if (properties.isNotEmpty()) {
                logEvent("user_properties_updated", properties)
                Napier.d("AppsFlyer user properties logged as event: $properties")
            }
        } catch (e: Exception) {
            Napier.e("Failed to set AppsFlyer user properties: ${e.message}", e)
        }
    }

    override fun flush() {
        // AppsFlyer handles events automatically, no manual flush needed
        Napier.d("AppsFlyer flush called (no-op)")
    }
}