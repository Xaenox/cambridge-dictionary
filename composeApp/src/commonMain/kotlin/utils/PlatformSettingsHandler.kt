package utils

/**
 * Platform-specific handler for opening device settings.
 */
expect class PlatformSettingsHandler {
    /**
     * Opens the device's Google account settings or general account settings.
     * @return true if settings were opened successfully, false otherwise
     */
    suspend fun openGoogleAccountSettings(): Boolean
}