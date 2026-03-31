package auth

import bridges.FirebaseAuthBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.coroutines.resume

actual class GoogleAuthUiProvider : KoinComponent {
    private val bridge: FirebaseAuthBridge by inject()

    actual suspend fun signIn(): Result<GoogleSignInData> =
        suspendCancellableCoroutine { cont ->
            bridge.signInWithGoogle { _, idToken, error ->
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (idToken != null) {
                    cont.resume(Result.success(GoogleSignInData(idToken = idToken)))
                } else {
                    cont.resume(Result.failure(Exception("Google sign-in failed - no token")))
                }
            }
        }
}
