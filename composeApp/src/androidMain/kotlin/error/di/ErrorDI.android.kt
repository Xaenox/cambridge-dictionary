package error.di

import analytics.UserIdConsumer
import error.domain.ErrorTracker
import error.domain.ErrorTrackerAndroid
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.module

actual val errorPlatformModule: Module = module {
    single { ErrorTrackerAndroid(
        get()
    ) }.binds(arrayOf(ErrorTracker::class, UserIdConsumer::class))
}