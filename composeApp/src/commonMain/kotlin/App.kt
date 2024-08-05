import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import org.jetbrains.compose.ui.tooling.preview.Preview
import root.RootComponent
import root.RootScreen
import utils.NewsreaderTypography

@Composable
@Preview
fun App(component: RootComponent) {
    MaterialTheme(
        typography = NewsreaderTypography()
    ) {
        RootScreen(component = component)
    }
}