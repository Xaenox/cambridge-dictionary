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

    // MARK: - resetPassword

    public func resetPassword(email: String, completion: @escaping ((any Error)?) -> Void) {
        Auth.auth().sendPasswordReset(withEmail: email) { error in
            completion(error)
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

    // MARK: - deleteUser

    public func deleteUser(completion: @escaping ((any Error)?) -> Void) {
        Auth.auth().currentUser?.delete { error in
            completion(error)
        } ?? completion(nil)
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
