package firebase

expect class FirebaseAuthDataSource {

    suspend fun signInGoogle(idToken: String?, accessToken: String?)
    suspend fun signInApple()
    suspend fun signInWithLoginPassword(email: String, password: String)
    suspend fun isLoggedIn(): Boolean
    suspend fun getUser(): User?

}