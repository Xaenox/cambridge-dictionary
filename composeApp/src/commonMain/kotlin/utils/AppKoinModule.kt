package utils

import DictionaryRepository
import analytics.AnonymousIdManager
import analytics.analyticsModule
import auth.AuthRepository
import error.di.errorModule
import feedback.di.feedbackModule
import feedback.data.AppInfoProvider as FeedbackAppInfoProvider
import io.ktor.client.*
import message.di.messageModule
import network.HttpClientConfig
import network.createPlatformHttpClient
import org.koin.dsl.binds
import org.koin.dsl.module
import purchases.PurchasesRepository
import purchases.PurchasesRepositoryImpl
import purchases.RevenueCatRepository
import purchases.SubscriptionManager
import remoteconfig.remoteConfigModule
import review.reviewModule
import settings.DefaultSettingsRepository
import settings.SettingsRepository
import storage.CacheStorage
import storage.LocalStorage
import storage.RemoteStorage
import update.updateModule
import utils.appInfo.AppInfoAdapter

val appKoinModule = module {
    includes(platformModule)
    includes(errorModule())
    includes(messageModule())
    includes(remoteConfigModule)
    includes(updateModule)
    includes(reviewModule)
    includes(feedbackModule)

    single<FeedbackAppInfoProvider> { AppInfoAdapter(get()) }
    
    single {
        LocalStorage(
            get(qualifier = PreferencesDataStoreQualifier),
            get(qualifier = CachesDataStoreQualifier),
            errorHandler = get()
        )
    }

    // Main HTTP client - DoH is handled internally by platform implementation
    single<HttpClient> {
        createPlatformHttpClient(
            config = HttpClientConfig(baseUrl = getApiBaseUrl()),
            dohResolver = null
        )
    }

    single { RemoteStorage(get()) }
    single { CacheStorage(get()) }
    single { DictionaryRepository(get(), get(), get()) }
    single { ComponentFactory() }
    single<SettingsRepository> { DefaultSettingsRepository(get()) }
    single { AnonymousIdManager(get(), get()) }
    // create at start to init user auth state (maybe should move to other component)
    single(createdAtStart = true) {
        AuthRepository(get(), get(), get(), get(),
            get(),
            get()
        )
    }

    // Subscription related dependencies
    single<PurchasesRepository> { PurchasesRepositoryImpl() } binds arrayOf(
        RevenueCatRepository::class,
        PurchasesRepository::class
    )
    single { SubscriptionManager(get(), get()) }
}
