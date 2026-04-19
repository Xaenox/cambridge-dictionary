package analytics

import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Koin module for analytics dependencies.
 */
val analyticsModule = module {
    single { AnalyticsFacade() }.binds(arrayOf(AnalyticsFacade::class, UserIdConsumer::class))
    single(qualifier = ComposedAnalyticsTrackerQualifier) { get<AnalyticsFacade>() }.binds(
        arrayOf(
            AnalyticsTracker::class,
        )
    )
    single {
        UserIdManagerImpl(get())
    }.binds(arrayOf(UserIdProvider::class, UserIdManager::class))

    single<feedback.data.UserIdProvider> {
        val userIdProvider = get<UserIdProvider>()
        object : feedback.data.UserIdProvider {
            override suspend fun provide(): String? {
                return withTimeoutOrNull(5_000) {
                    userIdProvider.getUserId()
                }
            }
        }
    }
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
