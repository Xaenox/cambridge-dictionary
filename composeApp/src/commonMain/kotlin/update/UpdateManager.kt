package update

import remoteconfig.RemoteConfigManager
import utils.Logger

class UpdateManager(
    private val remoteConfigManager: RemoteConfigManager,
    private val platformUpdateHandler: PlatformUpdateHandler
) {
    
    fun checkForUpdate(): UpdateInfo {
        val isForceUpdateEnabled = remoteConfigManager.getBoolean("force_update_enabled", false)
        val lastVersion = remoteConfigManager.getString("last_version", "1.0")
        val minRequiredVersion = remoteConfigManager.getString("min_required_version", "1.0")
        val updateTitle = remoteConfigManager.getString("update_title", "Update Required")
        val updateMessage = remoteConfigManager.getString("update_message", "A new version of the app is available. Please update to continue using the app.")
        val updateButtonText = remoteConfigManager.getString("update_button_text", "Update Now")

        Logger.w("lastVersion: $lastVersion, minRequiredVersion: $minRequiredVersion, updateTitle: $updateTitle, updateMessage: $updateMessage, updateButtonText: $updateButtonText, updateMessage: $updateMessage", tag = "OLOLOOL")

        val currentVersion = platformUpdateHandler.getCurrentAppVersion()
        val isUpdateRequired = isForceUpdateEnabled && isVersionLower(currentVersion, minRequiredVersion)
        val isUpdateAvailable = isVersionLower(currentVersion, lastVersion)

        return UpdateInfo(
            isUpdateRequired = isUpdateRequired,
            isUpdateAvailable = isUpdateAvailable,
            title = updateTitle,
            message = updateMessage,
            buttonText = updateButtonText,
            currentVersion = currentVersion,
            requiredVersion = minRequiredVersion
        )
    }
    
    fun openAppStore() {
        platformUpdateHandler.openAppStore()
    }
    
    private fun isVersionLower(currentVersion: String, requiredVersion: String): Boolean {
        return try {
            val current = parseVersion(currentVersion)
            val required = parseVersion(requiredVersion)
            
            for (i in 0 until maxOf(current.size, required.size)) {
                val currentPart = current.getOrNull(i) ?: 0
                val requiredPart = required.getOrNull(i) ?: 0
                
                when {
                    currentPart < requiredPart -> return true
                    currentPart > requiredPart -> return false
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }
    
    private fun parseVersion(version: String): List<Int> {
        return version.split(".").mapNotNull { it.toIntOrNull() }
    }
}

data class UpdateInfo(
    val isUpdateRequired: Boolean,
    val isUpdateAvailable: Boolean,
    val title: String,
    val message: String,
    val buttonText: String,
    val currentVersion: String,
    val requiredVersion: String
)

expect class PlatformUpdateHandler() {
    fun getCurrentAppVersion(): String
    fun openAppStore()
}