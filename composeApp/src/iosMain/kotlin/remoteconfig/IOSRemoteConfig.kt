package remoteconfig

import io.github.aakira.napier.Napier

/**
 * iOS implementation of RemoteConfig.
 * This is a stub implementation that returns default values.
 * In a real implementation, this would use the Firebase iOS SDK.
 */
class IOSRemoteConfigImpl : RemoteConfig {
    private val configValues = mutableMapOf<String, Any>()

    init {
        // Set default values
        configValues[RemoteConfig.KEY_AD_MOB_ENABLED] = false
        configValues["force_update_enabled"] = false
        configValues["last_version"] = "1.0"
        configValues["min_required_version"] = "1.0"
        configValues["update_title"] = "Update Required"
        configValues["update_message"] = "A new version of the app is available. Please update to continue using the app."
        configValues["update_button_text"] = "Update Now"
    }

    override fun initialize() {
        Napier.d("iOS Remote Config initialized (stub implementation)")
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        // In a real implementation, this would fetch values from Firebase
        Napier.d("iOS Remote Config fetchAndActivate called (stub implementation)")
        callback(true)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return (configValues[key] as? Boolean) ?: defaultValue
    }

    override fun getString(key: String, defaultValue: String): String {
        return (configValues[key] as? String) ?: defaultValue
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        return (configValues[key] as? Long) ?: defaultValue
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        return (configValues[key] as? Double) ?: defaultValue
    }

    override fun isAdMobEnabled(): Boolean {
        return getBoolean(RemoteConfig.KEY_AD_MOB_ENABLED, false)
    }
}