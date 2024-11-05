package firebase

import com.google.firebase.Firebase
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import dev.xaenox.dictionary.MainActivity
import kotlinx.coroutines.tasks.await
import auth.UserTokenManager

actual class FirebaseAuthDataSource(
    private val activity: MainActivity,
    private val userTokenManager: UserTokenManager
) {

    actual suspend fun signInWithGoogle(idToken: String?, accessToken: String?): Result<User> {
        val authCredential = GoogleAuthProvider.getCredential(idToken, accessToken)
        val authResult = Firebase.auth.signInWithCredential(authCredential).await()
        
        val result = authResult.getResultOfAuth()
        result.onSuccess { user ->
            userTokenManager.updateUserToken(user.id)
        }
        return result
    }

    actual suspend fun signInWithLoginPassword(email: String, password: String): Result<User> {
        val authResult = Firebase.auth.signInWithEmailAndPassword(email, password).await()
        authResult.getResultOfAuth().let { user ->
            user.onSuccess {
                userTokenManager.updateUserToken(it.id)
            }

        }
        return authResult.getResultOfAuth()

    }

    actual suspend fun signUpWithLoginPassword(email: String, password: String): Result<User> {
        val authResult = Firebase.auth.createUserWithEmailAndPassword(email, password).await()

        return authResult.getResultOfAuth()
    }

    actual suspend fun signInWithApple(): Result<User> {
        val provider = OAuthProvider.newBuilder("apple.com")
        provider.setScopes(listOf("email", "name"))

        val authResult =
            Firebase.auth.startActivityForSignInWithProvider(activity, provider.build()).await()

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
