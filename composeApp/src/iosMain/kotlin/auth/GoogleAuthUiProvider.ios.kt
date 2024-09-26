package auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.LocalUIViewController
import platform.UIKit.UIViewController

@Composable
internal actual fun GoogleLoginButton(
    onResponse: (GoogleSignInData) -> Unit,
    modifier: Modifier
) {
    val uiViewController = LocalUIViewController.current

    GoogleButtonUI(
        modifier = modifier,
        onClick = { googleLogin(uiViewController, onResponse) }
    )
}

private fun googleLogin(
    uiViewController: UIViewController,
    onLoggedIn: (GoogleSignInData) -> Unit
) {
    // Add Google sign i by cocoapods
    // Improts like: import cocoapods.GoogleSignIn.GIDSignIn
    //import cocoapods.GoogleSignIn.GIDSignInResult
    // Reference: https://github.com/euri16/cmp-google-login/blob/main/signin/src/iosMain/kotlin/dev/euryperez/loginsample/signin/GoogleLoginButton.ios.kt
//    GIDSignIn.sharedInstance.signInWithPresentingViewController(uiViewController) { result, error ->
//        when {
//            result != null -> onLoggedIn(GoogleSignInData(result.user.idToken?.tokenString.orEmpty(), result.user.accessToken.tokenString))
//            else -> TODO()
//        }
//    }
}