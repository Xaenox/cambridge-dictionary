package update

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import dev.xaenox.dictionary.ActivityProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger

actual class PlatformUpdateHandler : KoinComponent {

    private val activityProvider: ActivityProvider by inject()

    actual fun getCurrentAppVersion(): String {
        val currentActivity = activityProvider.getCurrentActivityOrNull()
        if (currentActivity == null) {
            Logger.e("Activity is null, returning default version", TAG)
            return "1.0"
        }

        return try {
            val packageInfo = currentActivity.packageManager.getPackageInfo(currentActivity.packageName, 0)
            packageInfo.versionName ?: "1.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }

    @SuppressLint("UseKtx")
    actual fun openAppStore() {
        val currentActivity = activityProvider.getCurrentActivityOrNull()
        if (currentActivity == null) {
            Logger.e("Activity is null, cannot open app store", TAG)
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "market://details?id=${currentActivity.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            currentActivity.startActivity(intent)
        } catch (e: Exception) {
            Logger.e("Failed to open Play Store via market://, trying web URL", TAG, e)
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = "https://play.google.com/store/apps/details?id=${currentActivity.packageName}".toUri()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                currentActivity.startActivity(intent)
            } catch (e: Exception) {
                Logger.e("Failed to open Play Store: ${e.message}", TAG, e)
            }
        }
    }

    companion object {
        private const val TAG = "PlatformUpdateHandler"
    }
}