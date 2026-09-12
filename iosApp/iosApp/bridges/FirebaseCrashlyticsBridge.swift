import Foundation
import FirebaseCrashlytics
import ComposeApp

@objc public class SwiftFirebaseCrashlyticsBridge: NSObject, FirebaseCrashlyticsBridge {

    public func setUserId(userId_ userId: String) {
        Crashlytics.crashlytics().setUserID(userId)
    }

    public func setCustomValue(value: String, forKey: String) {
        Crashlytics.crashlytics().setCustomValue(value, forKey: forKey)
    }

    public func recordError(domain: String, code: Int32, message: String) {
        let error = NSError(domain: domain, code: Int(code), userInfo: [NSLocalizedDescriptionKey: message])
        Crashlytics.crashlytics().record(error: error)
    }
}
