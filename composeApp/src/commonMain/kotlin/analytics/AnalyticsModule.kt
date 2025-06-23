package analytics

import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Koin module for analytics dependencies.
 */
val analyticsModule = module {
    // AnalyticsFacade as a singleton
    single { AnalyticsFacade() }.binds(arrayOf(AnalyticsFacade::class, AnalyticsTracker::class))
    
}
