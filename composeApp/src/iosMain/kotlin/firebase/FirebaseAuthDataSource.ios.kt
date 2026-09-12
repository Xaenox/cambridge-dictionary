package firebase

import bridges.FirebaseAuthBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger
import kotlin.coroutines.resume

actual class FirebaseAuthDataSource : KoinComponent {
    private val bridge: FirebaseAuthBridge by inject()
    private val TAG = "FirebaseAuthDataSource.iOS"

    actual fun getUser(): User? {
        val data = bridge.getCurrentUser() ?: return null
        return data.toUser()
    }

    actual suspend fun signInWithGoogle(idToken: String?, accessToken: String?): Result<User> =
        suspendCancellableCoroutine { cont ->
            bridge.signInWithGoogle { userData, _, error ->
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (userData != null) {
                    cont.resume(Result.success(userData.toUser()))
                } else {
                    cont.resume(Result.failure(AuthError("Google sign-in failed")))
                }
            }
        }

    actual suspend fun signInWithApple(): Result<User> =
        suspendCancellableCoroutine { cont ->
            bridge.signInWithApple { userData, error ->
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (userData != null) {
                    cont.resume(Result.success(userData.toUser()))
                } else {
                    cont.resume(Result.failure(AuthError("Apple sign-in failed")))
                }
            }
        }

    actual suspend fun signInWithLoginPassword(email: String, password: String): Result<User> =
        suspendCancellableCoroutine { cont ->
            bridge.signInWithEmail(email, password) { userData, error ->
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (userData != null) {
                    cont.resume(Result.success(userData.toUser()))
                } else {
                    cont.resume(Result.failure(AuthError("Email sign-in failed")))
                }
            }
        }

    actual suspend fun signUpWithLoginPassword(email: String, password: String): Result<User> =
        suspendCancellableCoroutine { cont ->
            bridge.signUpWithEmail(email, password) { userData, error ->
                if (error != null) {
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                } else if (userData != null) {
                    cont.resume(Result.success(userData.toUser()))
                } else {
                    cont.resume(Result.failure(AuthError("Sign-up failed")))
                }
            }
        }

    actual suspend fun resetPassword(email: String) {
        suspendCancellableCoroutine { cont ->
            bridge.resetPassword(email) { error ->
                if (error != null) Logger.e(tag = TAG, message = "Password reset failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun logout() {
        suspendCancellableCoroutine { cont ->
            bridge.logout { error ->
                if (error != null) Logger.e(tag = TAG, message = "Logout failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun deleteMe() {
        suspendCancellableCoroutine { cont ->
            bridge.deleteUser { error ->
                if (error != null) Logger.e(tag = TAG, message = "Delete failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    private fun Map<String, Any>.toUser(): User = User(
        id = this["id"] as? String ?: "",
        name = this["name"] as? String ?: "",
        email = this["email"] as? String ?: "",
        avatarURL = this["avatar"] as? String
    )
}
