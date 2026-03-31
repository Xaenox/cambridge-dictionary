package auth

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIROAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import utils.Logger
import kotlin.coroutines.resume

actual class GoogleAuthUiProvider {
    private val TAG = "GoogleAuthUiProvider.iOS"

    actual suspend fun signIn(): Result<GoogleSignInData> = suspendCancellableCoroutine { continuation ->
        val provider = FIROAuthProvider.providerWithProviderID("google.com")
        provider.setScopes(listOf("email", "profile"))

        provider.getCredentialWithUIDelegate(null) { credential, error ->
            if (error != null) {
                Logger.e(tag = TAG, message = "Google Sign-In failed: ${error.localizedDescription}")
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
                return@getCredentialWithUIDelegate
            }

            if (credential == null) {
                continuation.resume(Result.failure(Exception("Google credential is null")))
                return@getCredentialWithUIDelegate
            }

            FIRAuth.auth().signInWithCredential(credential) { result, signInError ->
                if (signInError != null) {
                    continuation.resume(Result.failure(Exception(signInError.localizedDescription)))
                } else {
                    val user = result?.user()
                    if (user != null) {
                        user.getIDTokenWithCompletion { token, tokenError ->
                            if (token != null) {
                                continuation.resume(Result.success(GoogleSignInData(idToken = token)))
                            } else {
                                continuation.resume(Result.failure(
                                    Exception(tokenError?.localizedDescription ?: "Failed to get ID token")
                                ))
                            }
                        }
                    } else {
                        continuation.resume(Result.failure(Exception("Google sign-in failed - no user")))
                    }
                }
            }
        }
    }
}
