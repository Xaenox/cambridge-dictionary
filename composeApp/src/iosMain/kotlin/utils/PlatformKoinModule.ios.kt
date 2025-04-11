package utils

import analytics.DeviceIdProvider
import com.russhwolf.settings.Settings
import com.russhwolf.settings.NSUserDefaultsSettings
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

actual val platformModule = module {
    single<Settings> { 
        NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
    }

    // Register DeviceIdProvider for iOS
    single { DeviceIdProvider() }
}
