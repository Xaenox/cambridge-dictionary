package auth

data class GoogleSignInData(
    val idToken: String,
)

data class GoogleAuthCredentials(val serverId: String)

expect class GoogleAuthUiProvider {
    suspend fun signIn(): Result<GoogleSignInData>
}
