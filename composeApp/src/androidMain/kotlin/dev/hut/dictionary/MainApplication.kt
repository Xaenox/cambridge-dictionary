package dev.hut.dictionary

import android.app.Application
import androidModule
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import dev.xaenox.dictionary.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import notifications.NotificationManager
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandler
import notifications.NotificationPermissionHandlerImpl
import notifications.NotificationTopicManager
import notifications.NotificationTopicManagerImpl
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.java.KoinJavaComponent.get
import purchases.SubscriptionManager
import settings.NotificationPreferences
import utils.appKoinModule

class MainApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    override fun onCreate() {
        super.onCreate()
        
        val notificationModule = module {
            single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl(get()) }
            single<NotificationTopicManager> { NotificationTopicManagerImpl() }
            single<NotificationManager> { NotificationManagerImpl(get()) }
            single<Settings> { SharedPreferencesSettings(getSharedPreferences("app_prefs", MODE_PRIVATE)) }
            single { NotificationPreferences(get()) }
        }
        
        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(appKoinModule, androidModule, notificationModule)
        }
        
        // Initialize RevenueCat and notifications
        applicationScope.launch {
            try {
                val subscriptionManager: SubscriptionManager = get(SubscriptionManager::class.java)
                subscriptionManager.initialize(BuildConfig.REVENUECAT_API_KEY)
                
                // Initialize FCM topic subscriptions based on preferences
                val topicManager: NotificationTopicManager = get(NotificationTopicManager::class.java)
                val notificationPrefs: NotificationPreferences = get(NotificationPreferences::class.java)
                val permissionHandler: NotificationPermissionHandler = get(NotificationPermissionHandler::class.java)
                
                if (permissionHandler.areNotificationsPermissionGranted()) {
                    if (notificationPrefs.wordOfTheDayEnabled) {
                        topicManager.subscribeToTopic(NotificationTopicManager.TOPIC_WORD_OF_THE_DAY)
                    }
                    if (notificationPrefs.newFeaturesEnabled) {
                        topicManager.subscribeToTopic(NotificationTopicManager.TOPIC_NEW_FEATURES)
                    }
                    if (notificationPrefs.weeklyDigestEnabled) {
                        topicManager.subscribeToTopic(NotificationTopicManager.TOPIC_WEEKLY_DIGEST)
                    }
                }
            } catch (e: Exception) {
                // Log error or handle appropriately
            }
        }
    }
}
