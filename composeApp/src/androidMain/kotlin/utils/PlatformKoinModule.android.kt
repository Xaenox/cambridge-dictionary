package utils

import analytics.DeviceIdProvider
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {
    single<Settings> { 
        SharedPreferencesSettings(
            get<android.content.Context>().getSharedPreferences(
                "app_settings",
                android.content.Context.MODE_PRIVATE
            )
        )
    }

    // Register DeviceIdProvider for Android
    single { DeviceIdProvider(androidContext()) }
    
    // Provide Android Context
    single<android.content.Context> { androidContext() }
}
