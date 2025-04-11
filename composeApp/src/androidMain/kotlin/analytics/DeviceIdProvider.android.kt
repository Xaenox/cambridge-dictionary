package analytics

import android.content.Context
import android.provider.Settings

/**
 * Android implementation of DeviceIdProvider.
 * Uses Android ID (Settings.Secure.ANDROID_ID) as a device-specific identifier.
 */
actual class DeviceIdProvider(private val context: Context) {
    /**
     * Get the Android ID as a device-specific identifier.
     * This ID persists across app reinstalls but changes on factory reset.
     * 
     * @return The Android ID string
     */
    actual fun getDeviceId(): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: fallbackDeviceId()
    }
    
    /**
     * Fallback method to generate a device ID if Android ID is not available.
     * This should rarely happen, but we provide a fallback just in case.
     * 
     * @return A randomly generated ID
     */
    private fun fallbackDeviceId(): String {
        val charPool = ('a'..'z') + ('A'..'Z') + ('0'..'9')
        val randomString = (1..16)
            .map { kotlin.random.Random.nextInt(0, charPool.size) }
            .map(charPool::get)
            .joinToString("")
        return "android-$randomString"
    }
}