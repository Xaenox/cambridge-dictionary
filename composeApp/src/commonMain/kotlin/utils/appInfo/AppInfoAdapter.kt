package utils.appInfo

import feedback.data.AppInfoProvider as FeedbackAppInfoProvider

class AppInfoAdapter(
    private val appInfoProvider: AppInfoProvider
) : FeedbackAppInfoProvider {
    override suspend fun provide(): Map<String, String> {
        val info = appInfoProvider.provide()
        return mapOf(
            "App Version" to info.version,
            "Build Number" to info.buildNumber,
            "Platform" to info.platform,
            "Locale" to info.locale,
            "Timezone" to info.timezone
        )
    }
}
