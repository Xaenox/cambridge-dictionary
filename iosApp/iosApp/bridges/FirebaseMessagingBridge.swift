import Foundation
import FirebaseMessaging
import ComposeApp

@objc public class SwiftFirebaseMessagingBridge: NSObject, FirebaseMessagingBridge {

    // MARK: - getToken

    public func getToken(completion: @escaping (String?, (any Error)?) -> Void) {
        Messaging.messaging().token { token, error in
            completion(token, error)
        }
    }

    // MARK: - deleteToken

    public func deleteToken(completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().deleteToken { error in
            completion(error)
        }
    }

    // MARK: - subscribeToTopic

    public func subscribeToTopic(topic: String, completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().subscribe(toTopic: topic) { error in
            completion(error)
        }
    }

    // MARK: - unsubscribeFromTopic

    public func unsubscribeFromTopic(topic: String, completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().unsubscribe(fromTopic: topic) { error in
            completion(error)
        }
    }
}
