package analytics

import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Koin module for Android-specific analytics dependencies.
 */
val analyticsModuleAndroid = module {
    // AmplitudeAnalytics for Android
    factory(named("amplitude")) { AmplitudeAnalyticsAndroid(androidContext()) }

    // FirebaseAnalytics for Android
    factory(named("firebase")) { FirebaseAnalyticsImpl(androidContext()) }

    // Register trackers with the AnalyticsFacade
    factory {
        val analyticsFacade = get<AnalyticsTracker>() as AnalyticsFacade
        val amplitudeTracker = get<AmplitudeAnalytics>(named("amplitude"))
        val firebaseTracker = get<AmplitudeAnalytics>(named("firebase"))

        analyticsFacade.registerTracker(amplitudeTracker)
        analyticsFacade.registerTracker(firebaseTracker)

        analyticsFacade
    }
}
