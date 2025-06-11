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

    private val activity
        get() = activityProvider.getCurrentActivityOrNull() ?: throw IllegalStateException("Activity is null")

    actual fun getCurrentAppVersion(): String {
        return try {
            val packageInfo = activity.packageManager.getPackageInfo(activity.packageName, 0)
            packageInfo.versionName ?: "1.0"
        } catch (e: PackageManager.NameNotFoundException) {
            "1.0"
        }
    }

    @SuppressLint("UseKtx")
    actual fun openAppStore() {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "market://details?id=${activity.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            Logger.e("Fallback failed to open Play Store: ${e.message}, try another one", TAG, e)
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = "https://play.google.com/store/apps/details?id=${activity.packageName}".toUri()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
            } catch (e: Exception) {
                Logger.e("Fallback failed to open Play Store: ${e.message}", TAG, e)
            }
        }
    }

    companion object {
        private const val TAG = "PlatformUpdateHandler"
    }
}