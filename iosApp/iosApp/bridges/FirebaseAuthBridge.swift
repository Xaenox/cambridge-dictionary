import Foundation
import FirebaseAuth
import ComposeApp
import AuthenticationServices

@objc public class SwiftFirebaseAuthBridge: NSObject, FirebaseAuthBridge {

    public func getCurrentUser() -> [String: Any]? {
        guard let user = Auth.auth().currentUser else { return nil }
        return [
            "id": user.uid,
            "name": user.displayName ?? "",
            "email": user.email ?? "",
            "avatar": user.photoURL?.absoluteString ?? ""
        ]
    }

    // MARK: - signInWithEmail

    public func signInWithEmail(email: String, password: String, completion: @escaping ([String: Any]?, (any Error)?) -> Void) {
        Auth.auth().signIn(withEmail: email, password: password) { result, error in
            if let error = error {
                completion(nil, error)
            } else if let user = result?.user {
                completion(self.userToDict(user), nil)
            } else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Sign in failed"]))
            }
        }
    }

    public func signInWithEmail(email: String, password: String) async throws -> [String: Any] {
        return try await withCheckedThrowingContinuation { continuation in
            signInWithEmail(email: email, password: password) { result, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let result = result {
                    continuation.resume(returning: result)
                } else {
                    continuation.resume(throwing: NSError(domain: "AuthError", code: -1))
                }
            }
        }
    }

    // MARK: - signUpWithEmail

    public func signUpWithEmail(email: String, password: String, completion: @escaping ([String: Any]?, (any Error)?) -> Void) {
        Auth.auth().createUser(withEmail: email, password: password) { result, error in
            if let error = error {
                completion(nil, error)
            } else if let user = result?.user {
                completion(self.userToDict(user), nil)
            } else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Sign up failed"]))
            }
        }
    }

    public func signUpWithEmail(email: String, password: String) async throws -> [String: Any] {
        return try await withCheckedThrowingContinuation { continuation in
            signUpWithEmail(email: email, password: password) { result, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let result = result {
                    continuation.resume(returning: result)
                } else {
                    continuation.resume(throwing: NSError(domain: "AuthError", code: -1))
                }
            }
        }
    }

    // MARK: - signInWithGoogle

    public func signInWithGoogle(completion: @escaping ([String: Any]?, String?, (any Error)?) -> Void) {
        let provider = OAuthProvider(providerID: "google.com")
        provider.scopes = ["email", "profile"]
        provider.getCredentialWith(nil) { credential, error in
            if let error = error {
                completion(nil, nil, error)
                return
            }
            guard let credential = credential else {
                completion(nil, nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "No credential"]))
                return
            }
            Auth.auth().signIn(with: credential) { result, signInError in
                if let signInError = signInError {
                    completion(nil, nil, signInError)
                } else if let user = result?.user {
                    user.getIDToken { token, tokenError in
                        completion(self.userToDict(user), token, tokenError)
                    }
                } else {
                    completion(nil, nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Google sign-in failed"]))
                }
            }
        }
    }

    public func signInWithGoogle() async throws -> ([String: Any], String) {
        return try await withCheckedThrowingContinuation { continuation in
            signInWithGoogle { result, token, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let result = result, let token = token {
                    continuation.resume(returning: (result, token))
                } else {
                    continuation.resume(throwing: NSError(domain: "AuthError", code: -1))
                }
            }
        }
    }

    // MARK: - signInWithApple

    public func signInWithApple(completion: @escaping ([String: Any]?, (any Error)?) -> Void) {
        let provider = OAuthProvider(providerID: "apple.com")
        provider.scopes = ["email", "name"]
        provider.getCredentialWith(nil) { credential, error in
            if let error = error {
                completion(nil, error)
                return
            }
            guard let credential = credential else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "No Apple credential"]))
                return
            }
            Auth.auth().signIn(with: credential) { result, signInError in
                if let signInError = signInError {
                    completion(nil, signInError)
                } else if let user = result?.user {
                    completion(self.userToDict(user), nil)
                } else {
                    completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Apple sign-in failed"]))
                }
            }
        }
    }

    public func signInWithApple() async throws -> [String: Any] {
        return try await withCheckedThrowingContinuation { continuation in
            signInWithApple { result, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let result = result {
                    continuation.resume(returning: result)
                } else {
                    continuation.resume(throwing: NSError(domain: "AuthError", code: -1))
                }
            }
        }
    }

    // MARK: - resetPassword

    public func resetPassword(email: String, completion: @escaping ((any Error)?) -> Void) {
        Auth.auth().sendPasswordReset(withEmail: email) { error in
            completion(error)
        }
    }

    public func resetPassword(email: String) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            resetPassword(email: email) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - logout

    public func logout(completion: @escaping ((any Error)?) -> Void) {
        do {
            try Auth.auth().signOut()
            completion(nil)
        } catch {
            completion(error)
        }
    }

    public func logout() async throws {
        return try await withCheckedThrowingContinuation { continuation in
            logout { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - deleteUser

    public func deleteUser(completion: @escaping ((any Error)?) -> Void) {
        Auth.auth().currentUser?.delete { error in
            completion(error)
        } ?? completion(nil)
    }

    public func deleteUser() async throws {
        return try await withCheckedThrowingContinuation { continuation in
            deleteUser { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - Helper

    private func userToDict(_ user: FirebaseAuth.User) -> [String: Any] {
        return [
            "id": user.uid,
            "name": user.displayName ?? "",
            "email": user.email ?? "",
            "avatar": user.photoURL?.absoluteString ?? ""
        ]
    }
}
