package firebase

import utils.Logger

actual class FirebaseAuthDataSource {

    private companion object {
        const val TAG = "FirebaseAuthDataSource"
    }

    actual fun getUser(): User? {
        Logger.w("getUser() not yet implemented for iOS", tag = TAG)
        return null
    }

    actual suspend fun logout() {
        Logger.w("logout() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun signInWithGoogle(
        idToken: String?,
        accessToken: String?
    ): Result<User> {
        Logger.w("signInWithGoogle() not yet implemented for iOS", tag = TAG)
        return Result.failure(UnsupportedOperationException("Google Sign-In is not yet implemented for iOS"))
    }

    actual suspend fun signInWithApple(): Result<User> {
        Logger.w("signInWithApple() not yet implemented for iOS", tag = TAG)
        return Result.failure(UnsupportedOperationException("Apple Sign-In is not yet implemented for iOS"))
    }

    actual suspend fun signInWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        Logger.w("signInWithLoginPassword() not yet implemented for iOS", tag = TAG)
        return Result.failure(UnsupportedOperationException("Login/password sign-in is not yet implemented for iOS"))
    }

    actual suspend fun signUpWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        Logger.w("signUpWithLoginPassword() not yet implemented for iOS", tag = TAG)
        return Result.failure(UnsupportedOperationException("Login/password sign-up is not yet implemented for iOS"))
    }

    actual suspend fun resetPassword(email: String) {
        Logger.w("resetPassword() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun deleteMe() {
        Logger.w("deleteMe() not yet implemented for iOS", tag = TAG)
    }

}