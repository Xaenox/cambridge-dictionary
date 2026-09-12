package feedback.data

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual class PlatformEmailSender : EmailSender {
    actual override fun sendEmail(toEmail: String, subject: String, body: String) {
        val encodedSubject = subject.replace(" ", "%20")
        val encodedBody = body.replace(" ", "%20").replace("\n", "%0A")
        val urlString = "mailto:$toEmail?subject=$encodedSubject&body=$encodedBody"
        
        NSURL.URLWithString(urlString)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}
