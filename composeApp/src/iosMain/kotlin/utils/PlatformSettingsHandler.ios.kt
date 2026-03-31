package utils

import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

actual class PlatformSettingsHandler {
    actual suspend fun openGoogleAccountSettings(): Boolean {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        return if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
            UIApplication.sharedApplication.openURL(settingsUrl)
            true
        } else {
            false
        }
    }
}
