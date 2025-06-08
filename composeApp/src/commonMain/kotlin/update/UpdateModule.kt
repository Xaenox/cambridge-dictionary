package update

import org.koin.dsl.module

val updateModule = module {
    single { PlatformUpdateHandler() }
    single { UpdateManager(get(), get()) }
}