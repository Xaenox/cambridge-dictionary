package error.di

import analytics.UserIdConsumer
import error.domain.ErrorTracker
import error.domain.ErrorTrackerIOS
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.module

actual val errorPlatformModule: Module = module {
    single { ErrorTrackerIOS(get()) }
        .binds(arrayOf(ErrorTracker::class, UserIdConsumer::class))
}