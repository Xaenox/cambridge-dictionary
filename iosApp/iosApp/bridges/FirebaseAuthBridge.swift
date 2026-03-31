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

    public func signInWithEmail(email: String, password: String, completion: @escaping ([String: Any]?, NSError?) -> Void) {
        Auth.auth().signIn(withEmail: email, password: password) { result, error in
            if let error = error {
                completion(nil, error as NSError)
            } else if let user = result?.user {
                completion(self.userToDict(user), nil)
            } else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Sign in failed"]))
            }
        }
    }

    public func signUpWithEmail(email: String, password: String, completion: @escaping ([String: Any]?, NSError?) -> Void) {
        Auth.auth().createUser(withEmail: email, password: password) { result, error in
            if let error = error {
                completion(nil, error as NSError)
            } else if let user = result?.user {
                completion(self.userToDict(user), nil)
            } else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Sign up failed"]))
            }
        }
    }

    public func signInWithGoogle(completion: @escaping ([String: Any]?, String?, NSError?) -> Void) {
        let provider = OAuthProvider(providerID: "google.com")
        provider.scopes = ["email", "profile"]
        provider.getCredentialWith(nil) { credential, error in
            if let error = error {
                completion(nil, nil, error as NSError)
                return
            }
            guard let credential = credential else {
                completion(nil, nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "No credential"]))
                return
            }
            Auth.auth().signIn(with: credential) { result, signInError in
                if let signInError = signInError {
                    completion(nil, nil, signInError as NSError)
                } else if let user = result?.user {
                    user.getIDToken { token, tokenError in
                        completion(self.userToDict(user), token, tokenError as NSError?)
                    }
                } else {
                    completion(nil, nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Google sign-in failed"]))
                }
            }
        }
    }

    public func signInWithApple(completion: @escaping ([String: Any]?, NSError?) -> Void) {
        let provider = OAuthProvider(providerID: "apple.com")
        provider.scopes = ["email", "name"]
        provider.getCredentialWith(nil) { credential, error in
            if let error = error {
                completion(nil, error as NSError)
                return
            }
            guard let credential = credential else {
                completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "No Apple credential"]))
                return
            }
            Auth.auth().signIn(with: credential) { result, signInError in
                if let signInError = signInError {
                    completion(nil, signInError as NSError)
                } else if let user = result?.user {
                    completion(self.userToDict(user), nil)
                } else {
                    completion(nil, NSError(domain: "AuthError", code: -1, userInfo: [NSLocalizedDescriptionKey: "Apple sign-in failed"]))
                }
            }
        }
    }

    public func resetPassword(email: String, completion: @escaping (NSError?) -> Void) {
        Auth.auth().sendPasswordReset(withEmail: email) { error in
            completion(error as NSError?)
        }
    }

    public func logout(completion: @escaping (NSError?) -> Void) {
        do {
            try Auth.auth().signOut()
            completion(nil)
        } catch {
            completion(error as NSError)
        }
    }

    public func deleteUser(completion: @escaping (NSError?) -> Void) {
        Auth.auth().currentUser?.delete { error in
            completion(error as NSError?)
        } ?? completion(nil)
    }

    private func userToDict(_ user: FirebaseAuth.User) -> [String: Any] {
        return [
            "id": user.uid,
            "name": user.displayName ?? "",
            "email": user.email ?? "",
            "avatar": user.photoURL?.absoluteString ?? ""
        ]
    }
}
