package utils.appInfo

data class AppInfo(
    val version: String,
    val buildNumber: String,
    val platform: String,
    val locale: String,
    val timezone: String,
)

interface AppInfoProvider {
    suspend fun provide(): AppInfo
}

expect class PlatformAppInfoProvider : AppInfoProvider {
    override suspend fun provide(): AppInfo
}
