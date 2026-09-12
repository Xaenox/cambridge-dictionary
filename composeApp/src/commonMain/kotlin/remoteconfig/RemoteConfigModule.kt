package remoteconfig

import org.koin.dsl.module
import remoteconfig.data.RemoteConfigAdapter
import remoteconfig.data.RemoteConfigDataSource
import remoteconfig.data.RemoteConfigRepositoryImpl
import remoteconfig.domain.RemoteConfigRepository
import remoteconfig.domain.usecase.*

/**
 * Koin module for remote config dependencies.
 */
val remoteConfigModule = module {
    // Platform-specific RemoteConfig implementation
    single<RemoteConfig> { RemoteConfigFactory.getRemoteConfig() }

    // Data layer
    single<RemoteConfigDataSource> { RemoteConfigAdapter(get()) }
    single<RemoteConfigRepository> { RemoteConfigRepositoryImpl(get()) }

    // Use cases
    factory { InitializeRemoteConfigUseCase(get()) }
    factory { FetchAndActivateRemoteConfigUseCase(get()) }
    factory { IsAdMobEnabledUseCase(get()) }
    factory { GetBooleanConfigUseCase(get()) }
    factory { GetStringConfigUseCase(get()) }
    factory { GetLongConfigUseCase(get()) }
    factory { GetDoubleConfigUseCase(get()) }

    // Manager
    single { RemoteConfigManager(get(), get(), get(), get(), get(), get(), get()) }
}
