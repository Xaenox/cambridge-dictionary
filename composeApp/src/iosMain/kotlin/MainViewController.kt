import androidx.compose.ui.window.ComposeUIViewController
import bridges.IosBridges
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.pause
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.stop
import platform.UIKit.UIViewController
import root.DefaultRootComponent
import utils.Logger

/**
 * Factory for LifecycleRegistry - exported to Swift since Decompose types
 * are not directly visible from the static framework.
 */
fun createLifecycleRegistry(): LifecycleRegistry = LifecycleRegistry()

/** Called from Swift when ScenePhase = .active */
fun lifecycleResume(lifecycle: LifecycleRegistry) { lifecycle.resume() }

/** Called from Swift when ScenePhase = .inactive */
fun lifecyclePause(lifecycle: LifecycleRegistry) { lifecycle.pause() }

/** Called from Swift when ScenePhase = .background */
fun lifecycleStop(lifecycle: LifecycleRegistry) { lifecycle.stop() }

/** Called from Swift on deinit */
fun lifecycleDestroy(lifecycle: LifecycleRegistry) { lifecycle.destroy() }

/** Called from Swift after creation */
fun lifecycleCreate(lifecycle: LifecycleRegistry) { lifecycle.create() }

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
