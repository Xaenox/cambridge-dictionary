package error.di

import error.domain.ErrorConvertor
import error.domain.ErrorHandler
import org.koin.core.module.Module
import org.koin.dsl.module

fun errorModule() = module {
    single<ErrorConvertor> { ErrorConvertor() }
    single<ErrorHandler> { ErrorHandler(get(), get(), get()) }

    includes(errorPlatformModule)
}

expect val errorPlatformModule: Module