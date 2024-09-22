package firebase

import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import dev.hut.dictionary.MainActivity
import kotlinx.coroutines.tasks.await

actual class FirebaseAuthDataSource(
    val activity: MainActivity
) {

    actual suspend fun signInWithGoogle(idToken: String?, accessToken: String?) {
        val authCredential = GoogleAuthProvider.getCredential(idToken, accessToken)
        val authResult = Firebase.auth.signInWithCredential(authCredential).await()
    }

    actual suspend fun signInWithLoginPassword(email: String, password: String) {
        val authResult = Firebase.auth.signInWithEmailAndPassword(email, password).await()
    }

    actual suspend fun signUpWithLoginPassword(email: String, password: String) {
        val authResult = Firebase.auth.createUserWithEmailAndPassword(email, password)
    }

    actual suspend fun signInWithApple() {
        val provider = OAuthProvider.newBuilder("apple.com")
        provider.setScopes(listOf("email", "name"))

        val authResult =
            Firebase.auth.startActivityForSignInWithProvider(activity, provider.build()).await()
    }

    actual suspend fun getUser(): User? = Firebase.auth.currentUser?.let { firebaseUser ->
        User(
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

}