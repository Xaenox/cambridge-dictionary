package analytics

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Koin module for Android-specific analytics dependencies.
 */
val analyticsModuleAndroid = module {
    // AmplitudeAnalytics for Android
    factory(AnalyticsPlatform.Amplitude) { AmplitudeAnalyticsAndroid(androidContext()) }
        .binds(
            arrayOf(
                AmplitudeAnalytics::class,
                AnalyticsTracker::class,
                UserIdConsumer::class
            )
        )

    // FirebaseAnalytics for Android
    factory(AnalyticsPlatform.Firebase) { FirebaseAnalyticsImpl(androidContext()) }.binds(
        arrayOf(
            FirebaseAnalyticsImpl::class,
            AnalyticsTracker::class,
            UserIdConsumer::class
        )
    )

    // AppsFlyerAnalytics for Android
    factory(AnalyticsPlatform.AppsFlyer) { AppsFlyerAnalyticsAndroid(androidContext()) }.binds(
        arrayOf(
            AppsFlyerAnalyticsAndroid::class,
            AnalyticsTracker::class,
            UserIdConsumer::class
        )
    )
}