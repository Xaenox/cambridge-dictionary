package analytics

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
 import com.google.android.gms.appset.AppSet
import com.google.android.gms.tasks.Tasks
import com.google.firebase.installations.FirebaseInstallations
import dev.xaenox.dictionary.ActivityProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import utils.Logger
import java.util.*

/**
 * Android implementation of DeviceIdProvider.
 * Uses privacy-compliant identifiers following Android and Amplitude best practices:
 * 1. App Set ID (preferred for analytics) - privacy-friendly, resets after 13 months
 * 2. Advertising ID (if available and not opted out) - user-resettable
 * 3. Firebase Installation ID - app-scoped, easily resettable
 * 4. Randomly generated UUID as fallback - follows Amplitude's 'R' prefix convention
 */
actual class DeviceIdProvider(
    private val context: Context,
) {

    private var randomUUID: String? = null

    /**
     * Get a privacy-compliant device identifier following Android and Amplitude recommendations.
     * Priority order:
     * 1. App Set ID - Google's recommended identifier for analytics, privacy-friendly
     * 2. Advertising ID - user-resettable, respects opt-out preferences  
     * 3. Firebase Installation ID - app-scoped identifier, recommended for non-ads use cases
     * 4. Random UUID - fallback option with 'R' prefix per Amplitude convention
     *
     * @return A device identifier string
     */
    actual suspend fun getDeviceId(): String {
        return getAdvertisingId() ?: getAppSetId() ?: getFirebaseInstallationId() ?: getRandomUUID()
    }

    /**
     * Get App Set ID - Google's recommended identifier for analytics.
     * App-scoped, resets after 13 months of app non-usage.
     * Privacy-friendly and designed specifically for analytics use cases.
     * 
     */
    private suspend fun getAppSetId(): String? {
        return withContext(Dispatchers.Default) {
            try {
                 val client = AppSet.getClient(context)
                 val task = client.appSetIdInfo
                 val appSetIdInfo = Tasks.await(task)
                "S${appSetIdInfo.id}"
            } catch (e: Exception) {
                Logger.e(throwable = e, message = "App Set ID not found", tag = TAG)
                null
            }
        }
    }

    /**
     * Get Advertising ID - respects user opt-out preferences.
     * Returns null if user has limited ad tracking or if unavailable.
     */
    private suspend fun getAdvertisingId(): String? {
        return withContext(Dispatchers.Default) {
            try {
                val adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context)
                if (!adInfo.isLimitAdTrackingEnabled) {
                    adInfo.id
                } else {
                    null // User has opted out of ad tracking
                }
            } catch (e: NoClassDefFoundError) {
                // java.time.Duration not available on Android API < 26 without core library desugaring
                // This happens with play-services-ads-identifier:18.2.0 on older devices
                Logger.e(throwable = e, message = "Advertising ID not available (missing java.time classes)", tag = TAG)
                null
            } catch (e: Exception) {
                Logger.e(throwable = e, message = "Advertising ID not found", tag = TAG)
                null // Service unavailable or other error
            }
        }
    }

    /**
     * Get Firebase Installation ID - app-scoped and easily resettable.
     * Recommended by Android for non-ads use cases.
     */
    private suspend fun getFirebaseInstallationId(): String? {
        return withContext(Dispatchers.Default) {
            try {
                val task = FirebaseInstallations.getInstance().id
                Tasks.await(task)
            } catch (e: Exception) {
                Logger.e(throwable = e, message = "Firebase ID not found", tag = TAG)
                null
            }
        }
    }

    /**
     * Generate a random UUID as fallback.
     * Uses 'R' prefix following Amplitude's convention for random IDs.
     *
     * @throws IllegalStateException if random UUID is null
     */
    @Throws(IllegalStateException::class)
    private fun getRandomUUID(): String {
        if (randomUUID == null) {
            randomUUID = "R" + UUID.randomUUID().toString()
        }

        return randomUUID ?: throw IllegalStateException("Random UUID is null")
    }

    companion object {
        private const val TAG = "DeviceIdProvider"
    }
}