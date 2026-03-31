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

    public func getToken() async throws -> String {
        return try await withCheckedThrowingContinuation { continuation in
            getToken { token, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let token = token {
                    continuation.resume(returning: token)
                } else {
                    continuation.resume(throwing: NSError(domain: "MessagingError", code: -1))
                }
            }
        }
    }

    // MARK: - deleteToken

    public func deleteToken(completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().deleteToken { error in
            completion(error)
        }
    }

    public func deleteToken() async throws {
        return try await withCheckedThrowingContinuation { continuation in
            deleteToken { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - subscribeToTopic

    public func subscribeToTopic(topic: String, completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().subscribe(toTopic: topic) { error in
            completion(error)
        }
    }

    public func subscribeToTopic(topic: String) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            subscribeToTopic(topic: topic) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - unsubscribeFromTopic

    public func unsubscribeFromTopic(topic: String, completion: @escaping ((any Error)?) -> Void) {
        Messaging.messaging().unsubscribe(fromTopic: topic) { error in
            completion(error)
        }
    }

    public func unsubscribeFromTopic(topic: String) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            unsubscribeFromTopic(topic: topic) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }
}
