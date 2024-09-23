package firebase

actual class FirebaseAuthDataSource {

    actual suspend fun getUser(): User? = User.mock()

    actual suspend fun logout() {
    }

    actual suspend fun signInWithGoogle(
        idToken: String?,
        accessToken: String?
    ): Result<User> {
        TODO("Not yet implemented")
    }

    actual suspend fun signInWithApple(): Result<User> {
        TODO("Not yet implemented")
    }

    actual suspend fun signInWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        TODO("Not yet implemented")
    }

    actual suspend fun signUpWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        TODO("Not yet implemented")
    }

    actual suspend fun resetPassword(email: String) {
    }

    actual suspend fun deleteMe() {
    }

}