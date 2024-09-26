package auth

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
internal actual fun GoogleLoginButton(
    onResponse: (GoogleSignInData) -> Unit,
    modifier: Modifier
) {
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("1044255754393-qgv7bllu5tlucdoo758l4e7btekfer2o.apps.googleusercontent.com")
        .requestEmail()
        .build()

    val activity = LocalContext.current as Activity
    // Should we change it to https://developer.android.com/identity/sign-in/credential-manager-siwg ?
    // No compose implementation yet..
    val googleSignInClient = GoogleSignIn.getClient(activity, gso)

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = task.getResult(ApiException::class.java)

                if (account.idToken != null && account.serverAuthCode != null) {
                    onResponse(GoogleSignInData(account.idToken!!, account.serverAuthCode!!))
                }
            } catch (e: ApiException) {
                // Add exception broadcast

                Log.w("TAG", "Google sign in failed", e)
            }
        }

    GoogleButtonUI(
        modifier = modifier,
        onClick = { launcher.launch(googleSignInClient.signInIntent) },
    )
}
