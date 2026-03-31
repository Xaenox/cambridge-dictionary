import Foundation
import FirebaseMessaging
import ComposeApp

@objc public class SwiftFirebaseMessagingBridge: NSObject, FirebaseMessagingBridge {

    public func getToken(completion: @escaping (String?, NSError?) -> Void) {
        Messaging.messaging().token { token, error in
            completion(token, error as NSError?)
        }
    }

    public func deleteToken(completion: @escaping (NSError?) -> Void) {
        Messaging.messaging().deleteToken { error in
            completion(error as NSError?)
        }
    }

    public func subscribeToTopic(topic: String, completion: @escaping (NSError?) -> Void) {
        Messaging.messaging().subscribe(toTopic: topic) { error in
            completion(error as NSError?)
        }
    }

    public func unsubscribeFromTopic(topic: String, completion: @escaping (NSError?) -> Void) {
        Messaging.messaging().unsubscribe(fromTopic: topic) { error in
            completion(error as NSError?)
        }
    }
}
