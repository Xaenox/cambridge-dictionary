package review

import org.koin.dsl.module

val reviewModule = module {
    single { PlatformReviewHandler() }
    single { AppReviewManager(get(), get()) }
}