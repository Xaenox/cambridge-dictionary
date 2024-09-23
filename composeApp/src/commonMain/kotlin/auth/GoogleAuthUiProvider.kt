package auth

expect class GoogleAuthUiProvider {
    suspend fun signIn(): GoogleSignInData?
}

data class GoogleSignInData(
    val idToken: String,
    val accessToken: String
)