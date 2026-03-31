import androidx.compose.ui.window.ComposeUIViewController
import bridges.IosBridges
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import platform.UIKit.UIViewController
import root.DefaultRootComponent
import utils.Logger

fun MainViewController(
    lifecycle: LifecycleRegistry,
    bridges: IosBridges
): UIViewController {
    Logger.init(true)
    initKoin(bridges)
    initializeServices()

    return ComposeUIViewController {
        App(
            DefaultRootComponent(
                DefaultComponentContext(lifecycle = lifecycle),
                getFactory()!!,
                getAnalytics()!!
            )
        )
    }
}
