package analytics

import platform.Foundation.NSUserDefaults
import platform.UIKit.UIDevice
import platform.Foundation.NSUUID

/**
 * iOS implementation of DeviceIdProvider.
 * Uses UIDevice.currentDevice.identifierForVendor as a device-specific identifier.
 */
actual class DeviceIdProvider {
    private val userDefaults = NSUserDefaults.standardUserDefaults
    private val deviceIdKey = "device_id_key"
    
    /**
     * Get a device-specific identifier.
     * On iOS, we use identifierForVendor if available, or a stored UUID if not.
     * This ID persists across app reinstalls but may change if all apps from the same vendor are uninstalled.
     * 
     * @return A device-specific identifier string
     */
    actual suspend fun getDeviceId(): String {
        // Try to get the stored device ID first
        val storedId = userDefaults.stringForKey(deviceIdKey)
        if (storedId != null) {
            return storedId
        }
        
        // If no stored ID, try to get the vendor identifier
        val vendorId = UIDevice.currentDevice.identifierForVendor?.UUIDString
        if (vendorId != null) {
            // Store it for future use
            userDefaults.setObject(vendorId, deviceIdKey)
            return vendorId
        }
        
        // If all else fails, generate a random UUID
        val fallbackId = "ios-${NSUUID().UUIDString}"
        userDefaults.setObject(fallbackId, deviceIdKey)
        return fallbackId
    }
}