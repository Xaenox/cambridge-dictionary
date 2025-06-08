package review

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

actual class PlatformReviewHandler : KoinComponent {
    
    private val context: Context by inject()
    
    actual fun requestReview() {
        try {
            val reviewManager = ReviewManagerFactory.create(context)
            val request = reviewManager.requestReviewFlow()
            
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result
                    
                    // Try to get the current activity
                    if (context is Activity) {
                        reviewManager.launchReviewFlow(context, reviewInfo)
                    } else {
                        // Fallback: open Play Store directly
                        openPlayStore()
                    }
                } else {
                    // Fallback: open Play Store directly
                    openPlayStore()
                }
            }
        } catch (e: Exception) {
            // Fallback: open Play Store directly
            openPlayStore()
        }
    }
    
    private fun openPlayStore() {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                data = android.net.Uri.parse("market://details?id=${context.packageName}")
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    data = android.net.Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                // Could not open store
            }
        }
    }
}