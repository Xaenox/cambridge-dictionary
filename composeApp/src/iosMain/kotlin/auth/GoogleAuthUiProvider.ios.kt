package auth

// use this[https://www.droidcon.com/2023/12/28/integrating-google-sign-in-into-kotlin-multiplatform/] version for iOS implementation to finish iOS
actual class GoogleAuthUiProvider {
    actual suspend fun signIn(): Result<GoogleSignInData> {
        TODO("Not yet implemented")
    }
}