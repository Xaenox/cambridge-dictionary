package dev.xaenox.dictionary

import android.app.Application
import analytics.AnalyticsFacade
import analytics.AnalyticsPlatform
import analytics.AnalyticsTracker
import analytics.analyticsModule
import analytics.analyticsModuleAndroid
import androidModule
import auth.GoogleAuthUiProvider
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import error.domain.ErrorHandler
import firebase.FirebaseAuthDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import notifications.NotificationManager
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandler
import notifications.NotificationPermissionHandlerImpl
import notifications.NotificationTopicManager
import notifications.NotificationTopicManagerImpl
import notifications.PermissionState
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import purchases.SubscriptionManager
import remoteconfig.RemoteConfigManager
import search.SearchPreferences
import settings.NotificationPreferences
import utils.PlatformSettingsHandler
import utils.appKoinModule
import utils.safeLaunch
import utils.toStateFlow

class MainApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val notificationModule by lazy {
        module {
            single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl(get()) }
            single<NotificationTopicManager> { NotificationTopicManagerImpl(get()) }
            single<NotificationManager> { NotificationManagerImpl(get(), get()) }
            single<Settings> {
                SharedPreferencesSettings(getSharedPreferences("app_prefs", MODE_PRIVATE))
            }
            single { NotificationPreferences(get()) }
            single { SearchPreferences(get()) }
            single { ActivityProvider(applicationScope) }
            factory { FirebaseAuthDataSource(get()) }
            factory { GoogleAuthUiProvider(get(), get(), get()) }
            factory { PlatformSettingsHandler(get()) }
        }
    }

    private val errorHandler: ErrorHandler by lazy { get() }

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(appKoinModule, androidModule, notificationModule, analyticsModule, analyticsModuleAndroid)
        }

        val remoteConfig = get<RemoteConfigManager>()
        remoteConfig.initialize()

        val amplitudeApiKey = BuildConfig.AMPLITUDE_API_KEY
        val appsflyerApiKey = BuildConfig.APPSFLYER_API_KEY
        val analyticsFacade = get<AnalyticsFacade>()
        val firebase = get<AnalyticsTracker>(AnalyticsPlatform.Firebase)
        val amplitude = get<AnalyticsTracker>(AnalyticsPlatform.Amplitude)
        val appsflyer = get<AnalyticsTracker>(AnalyticsPlatform.AppsFlyer)

        applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            firebase.initialize("")
            amplitude.initialize(amplitudeApiKey)
            appsflyer.initialize(appsflyerApiKey)

            analyticsFacade.registerTracker(firebase)
            analyticsFacade.registerTracker(amplitude)
            analyticsFacade.registerTracker(appsflyer)

            // Mark analytics as ready after all trackers are registered
            // This will flush any events that were buffered during app startup
            analyticsFacade.markReady()
        }

        applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            initializeSubscriptions()
            initializePushTopics()
        }
    }

    private suspend fun initializePushTopics() {
        val permissionHandler: NotificationPermissionHandler = get()

        applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            permissionHandler.permissionState.toStateFlow()
                .first { it is PermissionState.Granted } // await permission
            subscribeToTopics()
        }
    }

    private suspend fun subscribeToTopics() {
        val topicManager: NotificationTopicManager = get()
        topicManager.updateTopicsState()
    }

    private suspend fun initializeSubscriptions() {
        val subscriptionManager: SubscriptionManager = get()
        subscriptionManager.initialize(BuildConfig.REVENUECAT_API_KEY)
    }
}
