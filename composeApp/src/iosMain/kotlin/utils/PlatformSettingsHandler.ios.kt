package utils

actual class PlatformSettingsHandler {
    actual suspend fun openGoogleAccountSettings(): Boolean {
        // TODO: Implement iOS settings opening
        Logger.w("iOS settings opening not yet implemented", "PlatformSettingsHandler")
        return false
    }
}