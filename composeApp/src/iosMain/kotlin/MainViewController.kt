import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import root.DefaultRootComponent
import utils.Logger

fun MainViewController(
    lifecycle: LifecycleRegistry
) = ComposeUIViewController {
    Logger.init(true)
    initKoin()
    initializeServices()

    App(
        DefaultRootComponent(
            DefaultComponentContext(lifecycle = lifecycle),
            getFactory()!!,
            getAnalytics()!!
        )
    )
}
