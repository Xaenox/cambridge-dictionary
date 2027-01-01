package utils.appInfo

data class AppInfo(
    val version: String,
    val buildNumber: String,
    val platform: String,
    val locale: String,
    val timezone: String,
)

interface AppInfoProvider {
    /** Developer tools are disabled unless the platform explicitly identifies a debug build. */
    val isDebugBuild: Boolean get() = false

    suspend fun provide(): AppInfo
}

expect class PlatformAppInfoProvider : AppInfoProvider {
    override suspend fun provide(): AppInfo
}
