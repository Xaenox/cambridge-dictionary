package utils.appInfo

import kotlinx.datetime.TimeZone
import localization.LocaleProvider
import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

actual class PlatformAppInfoProvider(
    private val localeProvider: LocaleProvider
) : AppInfoProvider {
    actual override suspend fun provide(): AppInfo {
        val version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "unknown"
        val buildNumber = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleVersion") as? String ?: "unknown"
        val device = UIDevice.currentDevice
        val platform = "${device.systemName} ${device.systemVersion} (${device.model})"

        val currentLanguage = localeProvider.getCurrentLocale()
        val timezone = TimeZone.currentSystemDefault().id

        return AppInfo(
            version = version,
            buildNumber = buildNumber,
            platform = platform,
            locale = "${currentLanguage.code}_${currentLanguage.region}",
            timezone = timezone
        )
    }
}