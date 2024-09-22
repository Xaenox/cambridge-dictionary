package firebase

actual class FirebaseAuthDataSource {
    actual suspend fun signInGoogle(idToken: String?, accessToken: String?) {
    }

    actual suspend fun signInWithLoginPassword(email: String, password: String) {
    }

    actual suspend fun signInApple() {
    }

    actual suspend fun isLoggedIn() = false

    actual suspend fun getUser(): User? = User.mock()

}