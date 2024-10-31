import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.dsl.module
import utils.ComponentFactory
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.appKoinModule
import utils.createDataStore


var koinInstance: Koin? = null
    private set

fun getFactory(): ComponentFactory? = koinInstance?.get()


fun initKoin() {
    startKoin {
        koinInstance = koin
        modules(appKoinModule, iosModule)
    }
}

val iosModule = module {
    single<MediaController> { MediaController() }
    single { PlatformInteractionRepository() }
    single { createDataStore() }
}