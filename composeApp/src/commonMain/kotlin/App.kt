import androidx.compose.material.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import org.jetbrains.compose.ui.tooling.preview.Preview
import root.RootComponent
import root.RootScreen

@Composable
@Preview
fun App(component: RootComponent) {
    MaterialTheme {
        RootScreen(component = component)
    }
}