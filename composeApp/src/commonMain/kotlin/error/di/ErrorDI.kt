package il.gov.tlv.tlvbox.error.di

import error.domain.ErrorConvertor
import error.domain.ErrorHandler
import org.koin.dsl.module

fun errorModule() = module {
    single<ErrorConvertor> { ErrorConvertor() }
    single<ErrorHandler> { ErrorHandler(get(), get()) }
}