package firebase

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIRAuthDataResult
import cocoapods.FirebaseAuth.FIROAuthProvider
import cocoapods.FirebaseAuth.FIRGoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import utils.Logger
import kotlin.coroutines.resume

actual class FirebaseAuthDataSource {

    private companion object {
        const val TAG = "FirebaseAuthDataSource.iOS"
    }

    private val auth = FIRAuth.auth()

    actual fun getUser(): User? {
        val firebaseUser = auth.currentUser() ?: return null
        return User(
            id = firebaseUser.uid(),
            name = firebaseUser.displayName() ?: "",
            email = firebaseUser.email() ?: "",
            avatarURL = firebaseUser.photoURL()?.absoluteString
        )
    }

    actual suspend fun signInWithGoogle(
        idToken: String?,
        accessToken: String?
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        val credential = FIRGoogleAuthProvider.credentialWithIDToken(
            idToken ?: "",
            accessToken = accessToken ?: ""
        )
        auth.signInWithCredential(credential) { result: FIRAuthDataResult?, error: NSError? ->
            if (error != null) {
                Logger.e("Google sign-in failed: ${error.localizedDescription}", tag = TAG)
                continuation.resume(Result.failure(AuthError(error.localizedDescription)))
            } else {
                continuation.resume(result.toUserResult("Google auth failed"))
            }
        }
    }

    actual suspend fun signInWithApple(): Result<User> =
        suspendCancellableCoroutine { continuation ->
            val provider = FIROAuthProvider.providerWithProviderID("apple.com")
            provider.setScopes(listOf("email", "name"))

            provider.getCredentialWithUIDelegate(null) { credential, error ->
                if (error != null) {
                    Logger.e("Apple credential retrieval failed: ${error.localizedDescription}", tag = TAG)
                    continuation.resume(Result.failure(AuthError(error.localizedDescription)))
                    return@getCredentialWithUIDelegate
                }
                if (credential == null) {
                    Logger.e("Apple credential is null", tag = TAG)
                    continuation.resume(Result.failure(AuthError("Apple credential is null")))
                    return@getCredentialWithUIDelegate
                }
                auth.signInWithCredential(credential) { result, signInError ->
                    if (signInError != null) {
                        Logger.e("Apple sign-in failed: ${signInError.localizedDescription}", tag = TAG)
                        continuation.resume(Result.failure(AuthError(signInError.localizedDescription)))
                    } else {
                        continuation.resume(result.toUserResult("Apple auth failed"))
                    }
                }
            }
        }

    actual suspend fun signInWithLoginPassword(
        email: String,
        password: String
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        auth.signInWithEmail(email, password = password) { result, error ->
            if (error != null) {
                Logger.e("Email sign-in failed: ${error.localizedDescription}", tag = TAG)
                continuation.resume(Result.failure(AuthError(error.localizedDescription)))
            } else {
                continuation.resume(result.toUserResult("Email sign-in failed"))
            }
        }
    }

    actual suspend fun signUpWithLoginPassword(
        email: String,
        password: String
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        auth.createUserWithEmail(email, password = password) { result, error ->
            if (error != null) {
                Logger.e("Email sign-up failed: ${error.localizedDescription}", tag = TAG)
                continuation.resume(Result.failure(AuthError(error.localizedDescription)))
            } else {
                continuation.resume(result.toUserResult("Email sign-up failed"))
            }
        }
    }

    actual suspend fun resetPassword(email: String) {
        suspendCancellableCoroutine { continuation ->
            auth.sendPasswordResetWithEmail(email) { error ->
                if (error != null) {
                    Logger.e("Password reset failed: ${error.localizedDescription}", tag = TAG)
                }
                continuation.resume(Unit)
            }
        }
    }

    actual suspend fun logout() {
        try {
            auth.signOut(null)
        } catch (e: Exception) {
            Logger.e("Error signing out: ${e.message}", tag = TAG, throwable = e)
        }
    }

    actual suspend fun deleteMe() {
        suspendCancellableCoroutine { continuation ->
            auth.currentUser()?.deleteWithCompletion { error ->
                if (error != null) {
                    Logger.e("Delete account failed: ${error.localizedDescription}", tag = TAG)
                }
                continuation.resume(Unit)
            } ?: continuation.resume(Unit)
        }
    }

    private fun FIRAuthDataResult?.toUserResult(fallbackError: String = "Auth failed"): Result<User> {
        val user = this?.user() ?: return Result.failure(AuthError(fallbackError))
        return Result.success(
            User(
                id = user.uid(),
                name = user.displayName() ?: "",
                email = user.email() ?: "",
                avatarURL = user.photoURL()?.absoluteString
            )
        )
    }
}
