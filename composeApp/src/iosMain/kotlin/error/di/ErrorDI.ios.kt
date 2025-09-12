package error.di

import error.domain.ErrorTracker
import org.koin.core.module.Module
import org.koin.dsl.module

actual val errorPlatformModule: Module = module {
    single<ErrorTracker> {
        object : ErrorTracker {
            override fun trackError(throwable: Throwable, context: Map<String, String>) {
                // iOS-specific error tracking implementation
                // This can be implemented later with iOS crash reporting
            }
        }
    }
}