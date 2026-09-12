package analytics

/**
 * Interface for retrieving device-specific identifiers.
 * This is implemented differently on each platform to provide a device-specific ID
 * that can be used for analytics tracking.
 */
expect class DeviceIdProvider {
    /**
     * Get a device-specific identifier.
     * This ID should be persistent across app launches and reinstalls,
     * but may change if the app is completely removed or the device is reset.
     * 
     * @return A device-specific identifier string
     */
    suspend fun getDeviceId(): String
}