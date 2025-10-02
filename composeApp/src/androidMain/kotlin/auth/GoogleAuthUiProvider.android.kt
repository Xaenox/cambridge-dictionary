package auth

import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dev.xaenox.dictionary.ActivityProvider
import error.domain.GoogleCredentialsNotFoundError
import error.domain.ThirdPartyError
import utils.Logger

actual class GoogleAuthUiProvider(
    private val activityProvider: ActivityProvider,
    private val credentialManager: CredentialManager,
    private val credentials: GoogleAuthCredentials,
) {

    actual suspend fun signIn(): Result<GoogleSignInData> {
        return try {
            val credential = credentialManager.getCredential(
                context = activityProvider.getMainActivity(),
                request = getCredentialRequest()
            ).credential
            Logger.d("Received credential: $credential", "GoogleAuthUiProvider")
            Result.success(getGoogleUserFromCredential(credential))
        } catch (e: GetCredentialCancellationException) {
            Logger.w("cancelled: ${e.message}", "GoogleAuthUiProvider")
            Result.failure(e)
        } catch (e: GetCredentialException) {
            Logger.e("error: ${e.message}", "GoogleAuthUiProvider")

            // Check if this is a credentials not found error
            val errorMessage = e.message?.lowercase() ?: ""
            val isCredentialsNotFound = errorMessage.contains("sign_in_required") ||
                                      errorMessage.contains("no_credentials") ||
                                      errorMessage.contains("credential not found") ||
                                      errorMessage.contains("no account")

            if (isCredentialsNotFound) {
                Logger.w("No Google credentials found, need to add account", "GoogleAuthUiProvider")
                Result.failure(GoogleCredentialsNotFoundError(
                    "No Google account found on device. Please add a Google account in device settings.",
                    e
                ))
            } else {
                Result.failure(ThirdPartyError(e.errorMessage.toString(), cause = e))
            }
        }
    }

    private fun getGoogleUserFromCredential(credential: Credential): GoogleSignInData {
        return when {
            credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                try {
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)
                    GoogleSignInData(
                        idToken = googleIdTokenCredential.idToken,
                    )
                } catch (e: GoogleIdTokenParsingException) {
                    Logger.e(
                        "Received an invalid google id token response: ${e.message}",
                        "GoogleAuthUiProvider",
                    )
                    throw ThirdPartyError(e.message ?: "Unknown error", cause = e)
                }
            }

            else -> {
                Logger.w("Received an invalid credential type: ${credential.type}", "GoogleAuthUiProvider")
                throw ThirdPartyError("Invalid credential type: ${credential.type}", cause = null)
            }
        }
    }

    private fun getCredentialRequest(): GetCredentialRequest {
        return GetCredentialRequest.Builder()
            .addCredentialOption(getGoogleIdOption(serverClientId = credentials.serverId))
            .build()
    }

    private fun getGoogleIdOption(serverClientId: String): GetGoogleIdOption {
        return GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(serverClientId)
            .build()
    }
}
