package analytics

import org.koin.dsl.module

/**
 * Koin module for analytics dependencies.
 */
val analyticsModule = module {
    // AnalyticsFacade as a singleton
    single<AnalyticsTracker> { AnalyticsFacade() }
}
