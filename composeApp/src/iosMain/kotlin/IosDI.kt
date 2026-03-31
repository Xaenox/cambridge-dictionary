import analytics.AmplitudeAnalyticsIOS
import analytics.AnalyticsFacade
import analytics.AnalyticsPlatform
import analytics.AnalyticsTracker
import analytics.AmplitudeAnalytics
import analytics.ComposedAnalyticsTrackerQualifier
import analytics.FirebaseAnalyticsIOS
import analytics.analyticsModule
import auth.GoogleAuthUiProvider
import bridges.FirebaseAnalyticsBridge
import bridges.FirebaseAuthBridge
import bridges.FirebaseCrashlyticsBridge
import bridges.FirebaseFirestoreBridge
import bridges.FirebaseMessagingBridge
import bridges.FirebaseRemoteConfigBridge
import bridges.IosBridges
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import notifications.FCMTokenManager
import notifications.FCMTokenManagerImpl
import notifications.NotificationManager
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandler
import notifications.NotificationPermissionHandlerImpl
import notifications.NotificationTopicManager
import notifications.NotificationTopicManagerImpl
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.dsl.binds
import org.koin.dsl.module
import purchases.SubscriptionManager
import remoteconfig.RemoteConfigManager
import search.SearchPreferences
import settings.NotificationPreferences
import utils.ComponentFactory
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.PlatformSettingsHandler
import utils.appKoinModule
import utils.createPreferencesDataStore
import utils.createCachesDataStore
import utils.CachesDataStoreQualifier
import utils.PreferencesDataStoreQualifier
import utils.safeLaunch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import error.domain.ErrorHandler

var koinInstance: Koin? = null
    private set

private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

fun getFactory(): ComponentFactory? = koinInstance?.get()

fun getAnalytics(): AnalyticsTracker? = koinInstance?.get(qualifier = ComposedAnalyticsTrackerQualifier)

val analyticsModuleIOS = module {
    // Amplitude Analytics
    factory(AnalyticsPlatform.Amplitude) { AmplitudeAnalyticsIOS(get()) }
        .binds(arrayOf(AmplitudeAnalytics::class, AnalyticsTracker::class))

    // Firebase Analytics
    factory(AnalyticsPlatform.Firebase) { FirebaseAnalyticsIOS() }
        .binds(arrayOf(AnalyticsTracker::class))
}

val iosModule = module {
    // Platform services
    single<MediaController> { MediaController() }
    single { PlatformInteractionRepository() }
    factory { PlatformSettingsHandler() }

    // DataStore
    single(qualifier = PreferencesDataStoreQualifier) { createPreferencesDataStore() }
    single(qualifier = CachesDataStoreQualifier) { createCachesDataStore() }

    // Firebase
    single { FirebaseAuthDataSource() }
    single { FirebaseFirestoreDataSource() }

    // Auth
    factory { GoogleAuthUiProvider() }

    // Notifications
    single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl() }
    single<NotificationTopicManager> { NotificationTopicManagerImpl(get()) }
    single<NotificationManager> { NotificationManagerImpl() }
    single<FCMTokenManager> { FCMTokenManagerImpl() }

    // Preferences
    single { NotificationPreferences(get()) }
    single { SearchPreferences(get()) }
}

fun initKoin(bridges: IosBridges) {
    if (koinInstance != null) return // Prevent double initialization

    startKoin {
        koinInstance = koin
        modules(
            module {
                // Register bridges
                single<FirebaseAuthBridge> { bridges.auth }
                single<FirebaseFirestoreBridge> { bridges.firestore }
                single<FirebaseAnalyticsBridge> { bridges.analytics }
                single<FirebaseCrashlyticsBridge> { bridges.crashlytics }
                single<FirebaseMessagingBridge> { bridges.messaging }
                single<FirebaseRemoteConfigBridge> { bridges.remoteConfig }
            },
            appKoinModule, iosModule, analyticsModule, analyticsModuleIOS
        )
    }
}

private var servicesInitialized = false

fun initializeServices() {
    if (servicesInitialized) return
    servicesInitialized = true
    val koin = koinInstance ?: return

    // Initialize Remote Config
    val remoteConfig = koin.get<RemoteConfigManager>()
    remoteConfig.initialize()

    // Initialize Analytics
    val analyticsFacade = koin.get<AnalyticsFacade>()
    val firebase = koin.get<AnalyticsTracker>(AnalyticsPlatform.Firebase)
    val amplitude = koin.get<AnalyticsTracker>(AnalyticsPlatform.Amplitude)

    val errorHandler = koin.get<ErrorHandler>()

    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        firebase.initialize("")
        amplitude.initialize("") // TODO: Load Amplitude API key from configuration

        analyticsFacade.registerTracker(firebase)
        analyticsFacade.registerTracker(amplitude)
        analyticsFacade.markReady()
    }

    // Initialize subscriptions
    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        val subscriptionManager = koin.get<SubscriptionManager>()
        subscriptionManager.initialize("") // TODO: Load RevenueCat iOS API key from configuration
    }

    // Initialize push notification topics
    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        val permissionHandler = koin.get<NotificationPermissionHandler>()
        permissionHandler.checkNotificationPermission()
    }
}
