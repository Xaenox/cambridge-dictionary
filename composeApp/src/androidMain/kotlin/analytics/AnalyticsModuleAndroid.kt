package analytics

import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Koin module for Android-specific analytics dependencies.
 */
val analyticsModuleAndroid = module {
    // AmplitudeAnalytics for Android
    factory(named("amplitude")) { AmplitudeAnalyticsAndroid(androidContext()) }.binds(arrayOf(AmplitudeAnalytics::class, AnalyticsTracker::class))

    // FirebaseAnalytics for Android
    factory(named("firebase")) { FirebaseAnalyticsImpl(androidContext()) }.binds(arrayOf(FirebaseAnalyticsImpl::class, AnalyticsTracker::class))
    
    // AppsFlyerAnalytics for Android
    factory(named("appsflyer")) { AppsFlyerAnalyticsAndroid(androidContext()) }.binds(arrayOf(AppsFlyerAnalyticsAndroid::class, AnalyticsTracker::class))
}
