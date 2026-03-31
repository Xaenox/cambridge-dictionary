package review

import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.Foundation.NSURL

actual class PlatformReviewHandler {

    companion object {
        const val APP_STORE_ID = "PENDING_APP_STORE_ID"
    }

    actual fun requestReview() {
        try {
            // Use SKStoreReviewController for iOS 10.3+
            SKStoreReviewController.requestReview()
        } catch (e: Exception) {
            // Fallback: open App Store directly
            openAppStore()
        }
    }
    
    private fun openAppStore() {
        val appStoreUrl = "https://apps.apple.com/app/id${APP_STORE_ID}?action=write-review"
        
        NSURL.URLWithString(appStoreUrl)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}