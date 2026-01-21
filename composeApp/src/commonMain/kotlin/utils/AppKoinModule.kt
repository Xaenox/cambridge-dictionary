package utils

import DictionaryRepository
import analytics.AnonymousIdManager
import auth.AuthRepository
import error.di.errorModule
import io.ktor.client.*
import message.di.messageModule
import network.CompositeDoHResolver
import network.DoHResolver
import network.HttpClientConfig
import network.createPlatformHttpClient
import org.koin.core.qualifier.named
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

// Qualifier for the simple HTTP client used by DoH resolver (no DoH to avoid circular dependency)
val DoHHttpClientQualifier = named("doHHttpClient")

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
            get(qualifier = CachesDataStoreQualifier)
        )
    }

    // Simple HTTP client for DoH resolver (no DoH, no base URL)
    single<HttpClient>(qualifier = DoHHttpClientQualifier) {
        createPlatformHttpClient(
            config = HttpClientConfig(
                requestTimeoutMs = 10000,
                connectTimeoutMs = 5000,
                socketTimeoutMs = 10000
            ),
            dohResolver = null
        )
    }

    // DoH resolver using Google and Cloudflare
    single<DoHResolver> {
        CompositeDoHResolver(get<HttpClient>(qualifier = DoHHttpClientQualifier))
    }

    // Main HTTP client with DoH support and base URL
    single<HttpClient> {
        createPlatformHttpClient(
            config = HttpClientConfig(baseUrl = getApiBaseUrl()),
            dohResolver = get<DoHResolver>()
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
