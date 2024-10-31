package utils

import DictionaryRepository
import LocalStorage
import RemoteStorage
import auth.AuthRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module
import settings.SettingsRepository


val appKoinModule = module {
    single { LocalStorage(get()) }
    single<HttpClient> { getHttpClient() }
    single { RemoteStorage(get()) }
    single { DictionaryRepository(get(), get()) }
    single { ComponentFactory() }
    single { SettingsRepository() }
    single { AuthRepository(get(), get()) }
}