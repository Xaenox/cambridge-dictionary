package error.domain

import analytics.DeviceIdProvider
import analytics.UserIdConsumer
import cocoapods.FirebaseCrashlytics.FIRCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.Foundation.NSError
import platform.Foundation.NSLocalizedDescriptionKey
import utils.Logger
import utils.safeLaunch

class ErrorTrackerIOS(
    private val deviceIdProvider: DeviceIdProvider
) : ErrorTracker, UserIdConsumer {
    private val TAG = "ErrorTrackerIOS"
    private val crashlytics = FIRCrashlytics.crashlytics()
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        coroutineScope.safeLaunch(onException = {
            Logger.e(tag = TAG, message = "Failed to set device ID: ${it.message}", throwable = it)
        }) {
            crashlytics.setUserID(deviceIdProvider.getDeviceId())
        }
    }

    override fun trackError(tag: String?, error: Throwable) {
        crashlytics.setCustomValue(tag ?: TAG, forKey = "error_source")
        val nsError = NSError(
            domain = tag ?: TAG,
            code = 0,
            userInfo = mapOf(NSLocalizedDescriptionKey to (error.message ?: "Unknown error"))
        )
        crashlytics.recordError(nsError)
    }

    override fun setUserId(userId: String?) {
        if (userId == null) {
            coroutineScope.safeLaunch(onException = {
                Logger.e(tag = TAG, message = "Failed to reset user ID: ${it.message}", throwable = it)
            }) {
                crashlytics.setUserID(deviceIdProvider.getDeviceId())
            }
        } else {
            crashlytics.setUserID(userId)
        }
    }
}
