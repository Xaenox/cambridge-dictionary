package review

import android.content.Context
import androidx.core.net.toUri
import com.google.android.play.core.review.ReviewManagerFactory
import dev.xaenox.dictionary.ActivityProvider
import io.github.aakira.napier.Napier
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual class PlatformReviewHandler : KoinComponent {

    private val activityProvider: ActivityProvider by inject()

    actual fun requestReview() {
        try {
            val reviewManager = ReviewManagerFactory.create(activity as Context)
            val request = reviewManager.requestReviewFlow()

            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result

                    reviewManager.launchReviewFlow(activity, reviewInfo)
                } else {
                    openPlayStore()
                }
            }
        } catch (e: Exception) {
            Napier.e("Failed to request in-app review: ${e.message}", e)
            openPlayStore()
        }
    }

    private fun openPlayStore() {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                data = "market://details?id=${activity.packageName}".toUri()
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            Napier.e("Failed to open Play Store, try fallback: ${e.message}", e)
            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    data = "https://play.google.com/store/apps/details?id=${activity.packageName}".toUri()
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
            } catch (e: Exception) {
                Napier.e("Failed to open Play Store: ${e.message}", e)
            }
        }
    }

    private val activity
        get() = activityProvider.getCurrentActivityOrNull() ?: throw IllegalStateException("Activity is null")

}