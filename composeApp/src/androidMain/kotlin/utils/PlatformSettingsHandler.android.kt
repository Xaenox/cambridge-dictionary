package utils

import android.content.Intent
import android.provider.Settings
import dev.xaenox.dictionary.ActivityProvider

actual class PlatformSettingsHandler(
    private val activityProvider: ActivityProvider
) {
    actual suspend fun openGoogleAccountSettings(): Boolean {
        val activityResult = activityProvider.getMainActivity()
        if (activityResult.isFailure) {
            Logger.e("Activity not available to open settings", TAG)
            return false
        }
        val activity = activityResult.getOrThrow()

        return try {
            // Try to open Google account settings first
            val googleAccountIntent = Intent().apply {
                action = Settings.ACTION_SYNC_SETTINGS
                putExtra(Settings.EXTRA_AUTHORITIES, arrayOf("com.google"))
            }

            // Check if Google account settings intent can be resolved
            if (googleAccountIntent.resolveActivity(activity.packageManager) != null) {
                Logger.d("Opening Google account sync settings", TAG)
                activity.startActivity(googleAccountIntent)
                true
            } else {
                // Fallback to general account settings
                Logger.d("Google account settings not available, opening general account settings", TAG)
                val accountIntent = Intent(Settings.ACTION_SYNC_SETTINGS)
                activity.startActivity(accountIntent)
                true
            }
        } catch (e: Exception) {
            Logger.e("Failed to open settings: ${e.message}", TAG, e)
            try {
                // Final fallback to main settings
                val generalSettingsIntent = Intent(Settings.ACTION_SETTINGS)
                activity.startActivity(generalSettingsIntent)
                Logger.d("Opened general settings as fallback", TAG)
                true
            } catch (fallbackException: Exception) {
                Logger.e("Failed to open any settings: ${fallbackException.message}", TAG, fallbackException)
                false
            }
        }
    }

    companion object {
        private const val TAG = "PlatformSettingsHandler"
    }
}