package utils

import analytics.DeviceIdProvider
import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import localization.LocaleProvider
import org.koin.dsl.module
import utils.appInfo.AppInfoProvider

actual val platformModule = module {
    single<Settings> { 
        SharedPreferencesSettings(
            get<Context>().getSharedPreferences(
                "app_settings",
                Context.MODE_PRIVATE
            )
        )
    }

    // Register DeviceIdProvider for Android
    single { DeviceIdProvider(get<Context>()) }

    // Register platform-specific LocaleProvider for Android
    single<LocaleProvider> { LocaleProvider(get<Context>(), get()) }
    
    single<AppInfoProvider> { utils.appInfo.PlatformAppInfoProvider(get(), get()) }
}
