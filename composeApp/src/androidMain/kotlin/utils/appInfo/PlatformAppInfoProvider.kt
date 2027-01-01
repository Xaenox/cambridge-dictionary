package utils.appInfo

import android.content.Context
import android.content.pm.PackageInfo
import android.os.Build
import dev.xaenox.dictionary.BuildConfig
import kotlinx.datetime.TimeZone
import localization.LocaleProvider

actual class PlatformAppInfoProvider(
    private val context: Context,
    private val localeProvider: LocaleProvider
) : AppInfoProvider {
    override val isDebugBuild: Boolean = BuildConfig.DEBUG

    actual override suspend fun provide(): AppInfo {
        val packageInfo: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val version = packageInfo.versionName ?: "unknown"
        val buildNumber = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toString()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toString()
        }

        val currentLanguage = localeProvider.getCurrentLocale()

        return AppInfo(
            version = version,
            buildNumber = buildNumber,
            platform = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}, ${Build.MANUFACTURER} ${Build.MODEL})",
            locale = "${currentLanguage.code}_${currentLanguage.region}",
            timezone = TimeZone.currentSystemDefault().id
        )
    }
}