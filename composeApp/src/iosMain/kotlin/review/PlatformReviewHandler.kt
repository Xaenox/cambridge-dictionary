package review

import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.Foundation.NSURL

actual class PlatformReviewHandler {
    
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
        val appId = "YOUR_APP_ID" // Replace with actual App Store ID
        val appStoreUrl = "https://apps.apple.com/app/id$appId?action=write-review"
        
        NSURL.URLWithString(appStoreUrl)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}