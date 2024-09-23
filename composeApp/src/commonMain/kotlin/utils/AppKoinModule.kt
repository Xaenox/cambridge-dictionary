package utils

import DictionaryRepository
import LocalStorage
import auth.AuthRepository
import org.koin.dsl.module
import settings.SettingsRepository


val appKoinModule = module {
    single<LocalStorage> { LocalStorage() }
    single<DictionaryRepository> { DictionaryRepository(get()) }
    single { ComponentFactory() }
    single { SettingsRepository() }
    single { AuthRepository(get()) }
}