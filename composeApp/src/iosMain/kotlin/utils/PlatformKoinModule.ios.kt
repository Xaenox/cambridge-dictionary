package utils

import analytics.DeviceIdProvider
import com.russhwolf.settings.Settings
import com.russhwolf.settings.NSUserDefaultsSettings
import localization.LocaleProvider
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults
import utils.appInfo.AppInfoProvider

actual val platformModule = module {
    single<Settings> { 
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
    }

    // Register DeviceIdProvider for iOS
    single { DeviceIdProvider() }

    // Register platform-specific LocaleProvider for iOS
    single<LocaleProvider> { LocaleProvider(get()) }
    
    single<AppInfoProvider> { utils.appInfo.PlatformAppInfoProvider(get()) }
}
