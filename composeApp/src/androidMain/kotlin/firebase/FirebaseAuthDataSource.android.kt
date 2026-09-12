package firebase

import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import dev.xaenox.dictionary.ActivityProvider
import dev.xaenox.dictionary.MainActivity
import kotlinx.coroutines.tasks.await

actual class FirebaseAuthDataSource(
    private val activityProvider: ActivityProvider,
    private val credentialManager: CredentialManager
) {

    actual suspend fun signInWithGoogle(idToken: String?, accessToken: String?): Result<User> {
        val authCredential = GoogleAuthProvider.getCredential(idToken, accessToken)
        val authResult = Firebase.auth.signInWithCredential(authCredential).await()
        
        return authResult.getResultOfAuth()
    }

    actual suspend fun signInWithLoginPassword(email: String, password: String): Result<User> {
        val authResult = Firebase.auth.signInWithEmailAndPassword(email, password).await()
        return authResult.getResultOfAuth()

    }

    actual suspend fun signUpWithLoginPassword(email: String, password: String): Result<User> {
        val authResult = Firebase.auth.createUserWithEmailAndPassword(email, password).await()

        return authResult.getResultOfAuth()
    }

    actual suspend fun signInWithApple(): Result<User> {
        val activityResult = activityProvider.getMainActivity()
        if (activityResult.isFailure) {
            val exception = activityResult.exceptionOrNull()
                ?: IllegalStateException("Activity not available")
            return Result.failure(exception)
        }

        val provider = OAuthProvider.newBuilder("apple.com")
        provider.setScopes(listOf("email", "name"))

        val authResult = Firebase.auth.startActivityForSignInWithProvider(
            activityResult.getOrThrow(),
            provider.build()
        ).await()

        return authResult.getResultOfAuth()
    }

    actual fun getUser(): User? = Firebase.auth.currentUser?.let { firebaseUser ->
        User(
            firebaseUser.uid,
            firebaseUser.displayName ?: "",
            firebaseUser.email ?: "",
            firebaseUser.photoUrl?.encodedPath
        )
    }

    actual suspend fun logout() {
        Firebase.auth.signOut()
        // Clear Credential Manager state so user sees full account selection on next sign-in
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    actual suspend fun resetPassword(email: String) {
        Firebase.auth.sendPasswordResetEmail(email).await()
    }

    actual suspend fun deleteMe() {
        Firebase.auth.currentUser?.delete()?.await()
    }

    private fun AuthResult.getResultOfAuth(): Result<User> = user?.let { firebaseUser ->
        Result.success(
            User(
                firebaseUser.uid,
                firebaseUser.displayName ?: "",
                firebaseUser.email ?: "",
                firebaseUser.photoUrl?.encodedPath
            )
        )
    } ?: Result.failure(AuthError("Auth failed"))


}
