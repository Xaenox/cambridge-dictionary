package auth

import utils.Logger

// use this[https://www.droidcon.com/2023/12/28/integrating-google-sign-in-into-kotlin-multiplatform/] version for iOS implementation to finish iOS
actual class GoogleAuthUiProvider {

    private companion object {
        const val TAG = "GoogleAuthUiProvider"
    }

    actual suspend fun signIn(): Result<GoogleSignInData> {
        Logger.w("signIn() not yet implemented for iOS", tag = TAG)
        return Result.failure(UnsupportedOperationException("Google Sign-In is not yet implemented for iOS"))
    }
}