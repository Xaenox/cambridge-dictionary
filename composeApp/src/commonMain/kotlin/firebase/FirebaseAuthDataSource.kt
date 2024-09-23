package firebase

expect class FirebaseAuthDataSource {

    suspend fun signInWithGoogle(idToken: String?, accessToken: String?): Result<User>
    suspend fun signInWithApple(): Result<User>

    suspend fun signInWithLoginPassword(email: String, password: String): Result<User>
    suspend fun signUpWithLoginPassword(email: String, password: String): Result<User>
    suspend fun resetPassword(email: String)

    suspend fun getUser(): User?

    suspend fun logout()
    suspend fun deleteMe() // Required by https://support.google.com/googleplay/android-developer/answer/10144311?sjid=15305664772907419722-EU&visit_id=638626143770061855-2015760141&rd=1#account_deletion

}