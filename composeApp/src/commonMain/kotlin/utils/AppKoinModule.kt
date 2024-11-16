package utils

import DictionaryRepository
import LocalStorage
import RemoteStorage
import auth.AuthRepository
import il.gov.tlv.tlvbox.error.di.errorModule
import io.ktor.client.HttpClient
import message.di.messageModule
import org.koin.dsl.module
import purchases.PurchasesRepository
import purchases.PurchasesRepositoryImpl
import purchases.RevenueCatRepository
import purchases.RevenueCatRepositoryImpl
import purchases.SubscriptionManager
import settings.DefaultSettingsRepository
import settings.SettingsRepository
import storage.CacheStorage

val appKoinModule = module {
    includes(platformModule)
    includes(errorModule())
    includes(messageModule())
    single {
        LocalStorage(
            get(qualifier = PreferencesDataStoreQualifier),
            get(qualifier = CachesDataStoreQualifier)
        )
    }
    single<HttpClient> { getHttpClient() }
    single { RemoteStorage(get()) }
    single { CacheStorage(get()) }
    single { DictionaryRepository(get(), get(), get()) }
    single { ComponentFactory() }
    single<SettingsRepository> { DefaultSettingsRepository(get()) }
    single { AuthRepository(get(), get(), get(), get()) }

    // Subscription related dependencies
    single<RevenueCatRepository> { RevenueCatRepositoryImpl() }
    single<PurchasesRepository> { PurchasesRepositoryImpl() }
    single { SubscriptionManager(get(), get()) }
}
