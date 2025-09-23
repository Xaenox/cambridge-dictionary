package error.di

import error.domain.ErrorTracker
import org.koin.core.module.Module
import org.koin.dsl.module

actual val errorPlatformModule: Module = module {
    single<ErrorTracker> {
        object : ErrorTracker {
            override fun trackError(tag: String?, error: Throwable) {
                // Not implemented
            }
        }
    }
}