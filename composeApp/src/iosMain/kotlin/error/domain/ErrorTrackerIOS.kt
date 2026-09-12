package error.domain

import analytics.DeviceIdProvider
import analytics.UserIdConsumer
import bridges.FirebaseCrashlyticsBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger
import utils.safeLaunch

class ErrorTrackerIOS(
    private val deviceIdProvider: DeviceIdProvider
) : ErrorTracker, UserIdConsumer, KoinComponent {
    private val bridge: FirebaseCrashlyticsBridge by inject()
    private val TAG = "ErrorTrackerIOS"
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        coroutineScope.safeLaunch(onException = {
            Logger.e(tag = TAG, message = "Failed to set device ID: ${it.message}", throwable = it)
        }) {
            bridge.setUserId(deviceIdProvider.getDeviceId())
        }
    }

    override fun trackError(tag: String?, error: Throwable) {
        bridge.setCustomValue(tag ?: TAG, forKey = "error_source")
        bridge.recordError(tag ?: TAG, 0, error.message ?: "Unknown error")
    }

    override fun setUserId(userId: String?) {
        if (userId == null) {
            coroutineScope.safeLaunch(onException = {
                Logger.e(tag = TAG, message = "Failed to reset user ID", throwable = it)
            }) {
                bridge.setUserId(deviceIdProvider.getDeviceId())
            }
        } else {
            bridge.setUserId(userId)
        }
    }
}
