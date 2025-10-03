import analytics.AmplitudeAnalyticsIOS
import analytics.AnalyticsTracker
import analytics.AmplitudeAnalytics
import analytics.AnalyticsPlatform
import analytics.ComposedAnalyticsTrackerQualifier
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.qualifier.qualifier
import org.koin.dsl.binds
import org.koin.dsl.module
import utils.ComponentFactory
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.PlatformSettingsHandler
import utils.appKoinModule
import utils.createDataStore


var koinInstance: Koin? = null
    private set

fun getFactory(): ComponentFactory? = koinInstance?.get()

fun getAnalytics(): AnalyticsTracker? = koinInstance?.get(qualifier = ComposedAnalyticsTrackerQualifier)


fun initKoin() {
    startKoin {
        koinInstance = koin
        modules(appKoinModule, iosModule, analyticsModuleIOS)
    }
}

val analyticsModuleIOS = module {
    // AmplitudeAnalytics for iOS
    factory(AnalyticsPlatform.Amplitude) { AmplitudeAnalyticsIOS(get()) }
        .binds(arrayOf(AmplitudeAnalytics::class, AnalyticsTracker::class))
}

val iosModule = module {
    single<MediaController> { MediaController() }
    single { PlatformInteractionRepository() }
    single { createDataStore() }
    factory { PlatformSettingsHandler() }
}