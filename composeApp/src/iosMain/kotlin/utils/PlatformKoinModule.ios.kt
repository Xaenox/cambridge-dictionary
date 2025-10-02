package utils

import analytics.DeviceIdProvider
import com.russhwolf.settings.Settings
import com.russhwolf.settings.NSUserDefaultsSettings
import localization.LocaleProvider
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual val platformModule = module {
    single<Settings> { 
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
    }

    // Register DeviceIdProvider for iOS
    single { DeviceIdProvider() }

    // Register platform-specific LocaleProvider for iOS
    single<LocaleProvider> { LocaleProvider(get()) }
}
