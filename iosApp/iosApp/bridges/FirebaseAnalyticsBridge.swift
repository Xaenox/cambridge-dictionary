import Foundation
import FirebaseAnalytics
import ComposeApp

@objc public class SwiftFirebaseAnalyticsBridge: NSObject, FirebaseAnalyticsBridge {

    public func logEvent(name: String, parameters: [String: Any]?) {
        Analytics.logEvent(name, parameters: parameters)
    }

    public func setUserId(userId: String?) {
        Analytics.setUserID(userId)
    }

    public func setUserProperty(name: String, value: String) {
        Analytics.setUserProperty(value, forName: name)
    }
}
