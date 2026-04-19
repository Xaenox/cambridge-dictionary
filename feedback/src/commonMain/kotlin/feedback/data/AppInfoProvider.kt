package feedback.data

interface AppInfoProvider {
    suspend fun provide(): Map<String, String>
}