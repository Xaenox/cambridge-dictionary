package dev.hut.dictionary

import android.app.Application
import androidModule
import dev.xaenox.dictionary.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.get
import purchases.SubscriptionManager
import utils.appKoinModule

class MainApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    override fun onCreate() {
        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(appKoinModule, androidModule)
        }
        
        // Initialize RevenueCat
        applicationScope.launch {
            val subscriptionManager: SubscriptionManager = get(SubscriptionManager::class.java)
            subscriptionManager.initialize(BuildConfig.REVENUECAT_API_KEY)
        }
        
        super.onCreate()
    }
}
