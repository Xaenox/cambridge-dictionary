package firebase

expect class FirebaseStorage {

    suspend fun signInGoogle()
    suspend fun signInApple()
    suspend fun signInWithLoginPassword(email: String, password: String)

}