package review

import android.content.Context
import androidx.core.net.toUri
import com.google.android.play.core.review.ReviewManagerFactory
import dev.xaenox.dictionary.ActivityProvider
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger

actual class PlatformReviewHandler : KoinComponent {

    private val activityProvider: ActivityProvider by inject()

    actual fun requestReview() {
        val currentActivity = activityProvider.getCurrentActivityOrNull()
        if (currentActivity == null) {
            Logger.e("Activity is null, cannot request review", TAG)
            return
        }

        try {
            val reviewManager = ReviewManagerFactory.create(currentActivity as Context)
            val request = reviewManager.requestReviewFlow()

            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result
                    reviewManager.launchReviewFlow(currentActivity, reviewInfo)
                } else {
                    openPlayStore(currentActivity)
                }
            }
        } catch (e: Exception) {
            Logger.e("Failed to request in-app review: ${e.message}", TAG, e)
            openPlayStore(currentActivity)
        }
    }

    private fun openPlayStore(activity: dev.xaenox.dictionary.MainActivity) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                data = "market://details?id=${activity.packageName}".toUri()
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            Logger.e("Failed to open Play Store via market://, trying web URL", TAG, e)
            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    data = "https://play.google.com/store/apps/details?id=${activity.packageName}".toUri()
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
            } catch (e: Exception) {
                Logger.e("Failed to open Play Store: ${e.message}", TAG, e)
            }
        }
    }

    companion object {
        private const val TAG = "PlatformReviewHandler"
    }
}