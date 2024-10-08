package firebase

expect class FirebaseAuthDataSource {

    suspend fun signInWithGoogle(idToken: String?, accessToken: String?): Result<User>
    suspend fun signInWithApple(): Result<User>

    suspend fun signInWithLoginPassword(email: String, password: String): Result<User>
    suspend fun signUpWithLoginPassword(email: String, password: String): Result<User>
    suspend fun resetPassword(email: String)

    fun getUser(): User?

    suspend fun logout()
    suspend fun deleteMe()

}