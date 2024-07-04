import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import root.DefaultRootComponent
import utils.ComponentFactory

fun MainViewController(
    lifecycle: LifecycleRegistry
) = ComposeUIViewController {
    App(
        DefaultRootComponent(
            DefaultComponentContext(lifecycle = lifecycle),
            ComponentFactory()
        )
    )
}