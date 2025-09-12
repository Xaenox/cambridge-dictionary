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
import error.domain.ThirdPartyError
import utils.Logger

actual class GoogleAuthUiProvider(
    private val activityProvider: ActivityProvider,
    private val credentialManager: CredentialManager,
    private val credentials: GoogleAuthCredentials,
) {

    actual suspend fun signIn(): GoogleSignInData? {
        return try {
            val credential = credentialManager.getCredential(
                context = activityProvider.getMainActivity(),
                request = getCredentialRequest()
            ).credential
            Logger.d("Received credential: $credential", "GoogleAuthUiProvider")
            getGoogleUserFromCredential(credential)
        } catch (e: GetCredentialCancellationException) {
            Logger.w("cancelled: ${e.message}", "GoogleAuthUiProvider")
            return null
        } catch (e: GetCredentialException) {
            Logger.e("error: ${e.message}", "GoogleAuthUiProvider")
            throw ThirdPartyError(e.errorMessage.toString(), cause = e)
        } catch (e: NullPointerException) {
            Logger.w("error: ${e.message}", "GoogleAuthUiProvider")
            throw ThirdPartyError(e.message ?: "Unknown error", cause = e)
        }
    }

    private fun getGoogleUserFromCredential(credential: Credential): GoogleSignInData? {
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
