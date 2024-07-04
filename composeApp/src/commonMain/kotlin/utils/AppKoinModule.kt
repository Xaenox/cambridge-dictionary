package utils

import DictionaryRepository
import LocalStorage
import org.koin.dsl.module


val appKoinModule = module {
    single<LocalStorage> { LocalStorage() }
    single<DictionaryRepository> { DictionaryRepository(get()) }
    single { ComponentFactory() }
}