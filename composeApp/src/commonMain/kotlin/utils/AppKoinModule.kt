package utils

import DictionaryRepository
import analytics.AnonymousIdManager
import auth.AuthRepository
import error.di.errorModule
import io.ktor.client.*
import message.di.messageModule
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

val appKoinModule = module {
    includes(platformModule)
    includes(errorModule())
    includes(messageModule())
    includes(remoteConfigModule)
    includes(updateModule)
    includes(reviewModule)
    single {
        LocalStorage(
            get(qualifier = PreferencesDataStoreQualifier),
            get(qualifier = CachesDataStoreQualifier),
            errorHandler = get()
        )
    }
    single<HttpClient> { getHttpClient() }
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
