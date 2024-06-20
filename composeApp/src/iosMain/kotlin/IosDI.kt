import org.koin.core.Koin
import org.koin.core.context.startKoin
import utils.ComponentFactory
import utils.appKoinModule


var koinInstance: Koin? = null
    private set

fun getFactory(): ComponentFactory? = koinInstance?.get()


fun initKoin() {
    startKoin {
        koinInstance = koin
        modules(appKoinModule)
    }
}