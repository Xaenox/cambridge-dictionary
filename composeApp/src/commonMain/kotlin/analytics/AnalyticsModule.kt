package analytics

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Koin module for analytics dependencies.
 */
val analyticsModule = module {
    // AnalyticsFacade as a singleton
    single { AnalyticsFacade() }.binds(arrayOf(AnalyticsFacade::class, AnalyticsTracker::class))
    single {
        UserIdManagerImpl(get())
    }.binds(arrayOf(UserIdProvider::class, UserIdManager::class))
}

sealed class AnalyticsPlatform : Qualifier {
    object Amplitude : AnalyticsPlatform() {
        override val value: QualifierValue
            get() = "amplitude"
    }

    object Firebase : AnalyticsPlatform() {
        override val value: QualifierValue
            get() = "firebase"
    }

    object AppsFlyer : AnalyticsPlatform() {
        override val value: QualifierValue
            get() = "appsflyer"
    }
}