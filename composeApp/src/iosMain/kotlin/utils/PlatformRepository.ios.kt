package utils

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual class PlatformInteractionRepository {

    actual fun openLink(uri: String) {
        NSURL.URLWithString(uri)?.let {
            UIApplication.sharedApplication.run {
                if (canOpenURL(it)) openURL(it)
            }

        }
    }

}