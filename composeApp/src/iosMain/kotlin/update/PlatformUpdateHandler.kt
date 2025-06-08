package update

import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual class PlatformUpdateHandler {
    
    actual fun getCurrentAppVersion(): String {
        val bundle = NSBundle.mainBundle
        return bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "1.0"
    }
    
    actual fun openAppStore() {
        val appId = "YOUR_APP_ID" // Replace with actual App Store ID
        val appStoreUrl = "https://apps.apple.com/app/id$appId"
        
        NSURL.URLWithString(appStoreUrl)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}