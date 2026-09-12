package auth

import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dev.xaenox.dictionary.ActivityProvider
import error.domain.GoogleConfigurationError
import error.domain.GoogleCredentialsNotFoundError
import error.domain.GoogleRetryableError
import error.domain.GoogleUnsupportedError
import error.domain.ThirdPartyError
import error.domain.UserCancelledException
import utils.Logger
import java.util.UUID

actual class GoogleAuthUiProvider(
    private val activityProvider: ActivityProvider,
    private val credentialManager: CredentialManager,
    private val credentials: GoogleAuthCredentials,
) {

    actual suspend fun signIn(): Result<GoogleSignInData> {
        val activityResult = activityProvider.getMainActivity()
        if (activityResult.isFailure) {
            Logger.e("Activity not available for Google Sign-In", "GoogleAuthUiProvider")
            val exception = activityResult.exceptionOrNull()
                ?: IllegalStateException("Activity not available")
            return Result.failure(exception)
        }
        val activity = activityResult.getOrThrow()

        return try {
            val credential = credentialManager.getCredential(
                context = activity,
                request = getCredentialRequest()
            ).credential
            Logger.d("Received credential: $credential", "GoogleAuthUiProvider")
            Result.success(getGoogleUserFromCredential(credential))
        } catch (e: GetCredentialCancellationException) {
            Logger.d("User cancelled Google Sign-In", "GoogleAuthUiProvider")
            Result.failure(UserCancelledException("User cancelled sign-in", e))
        } catch (e: GetCredentialException) {
            Logger.e("GetCredentialException: ${e::class.simpleName} - ${e.message}", "GoogleAuthUiProvider")
            Result.failure(mapCredentialException(e))
        }
    }

    private fun mapCredentialException(e: GetCredentialException): Throwable {
        return when (e) {
            is NoCredentialException -> {
                Logger.w("No Google credentials found on device", "GoogleAuthUiProvider")
                GoogleCredentialsNotFoundError(
                    "No Google account found on device. Please add a Google account in device settings.",
                    e
                )
            }
            is GetCredentialProviderConfigurationException -> {
                Logger.e("Configuration error - check SHA-1 and Client ID", "GoogleAuthUiProvider")
                GoogleConfigurationError(
                    "Unable to sign in with Google. Please try again later.",
                    e
                )
            }
            is GetCredentialUnsupportedException -> {
                Logger.w("Device doesn't support Credential Manager", "GoogleAuthUiProvider")
                GoogleUnsupportedError(
                    "Google Sign-In is not available on this device. Please use email.",
                    e
                )
            }
            is GetCredentialInterruptedException -> {
                Logger.w("Sign-in was interrupted, can retry", "GoogleAuthUiProvider")
                GoogleRetryableError(
                    "Sign-in was interrupted. Please try again.",
                    e
                )
            }
            else -> {
                // Fallback: check error message for additional patterns
                val errorMessage = e.message?.lowercase() ?: ""
                val isCredentialsNotFound = errorMessage.contains("sign_in_required") ||
                        errorMessage.contains("no_credentials") ||
                        errorMessage.contains("credential not found") ||
                        errorMessage.contains("no account") ||
                        errorMessage.contains("no credentials available") ||
                        errorMessage.contains("cannot find a matching credential")

                if (isCredentialsNotFound) {
                    Logger.w("Detected no credentials from error message: ${e.message}", "GoogleAuthUiProvider")
                    GoogleCredentialsNotFoundError(
                        "No Google account found on device. Please add a Google account in device settings.",
                        e
                    )
                } else {
                    Logger.e("Unknown credential error: ${e.message}", "GoogleAuthUiProvider")
                    ThirdPartyError(
                        "Unable to sign in with Google. Please try again or use email.",
                        e
                    )
                }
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
        val nonce = generateNonce()
        return GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(true)
            .setServerClientId(serverClientId)
            .setNonce(nonce)
            .build()
    }

    private fun generateNonce(): String {
        return UUID.randomUUID().toString()
    }
}
