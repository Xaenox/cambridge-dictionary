package error.domain

import analytics.DeviceIdProvider
import analytics.UserIdConsumer
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import utils.safeLaunch

class ErrorTrackerAndroid(
    private val deviceIdProvider: DeviceIdProvider
) : ErrorTracker, UserIdConsumer {
    private val tracker = FirebaseCrashlytics.getInstance()

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        coroutineScope.safeLaunch(onException = {
            trackError(TAG, it)
        }) {
            tracker.setUserId(deviceIdProvider.getDeviceId())
        }
    }
    override fun trackError(tag: String?, error: Throwable) {
        tracker.setCustomKey(ERROR_SOURCE_KEY, tag ?: TAG)
        tracker.recordException(error)
    }

    override fun setUserId(userId: String?) {
        if (userId == null) {
            coroutineScope.safeLaunch(onException = {
                trackError(TAG, it)
            }) {
                tracker.setUserId(deviceIdProvider.getDeviceId())
            }
        } else {
            tracker.setUserId(userId)
        }
    }

    companion object Companion {
        private const val TAG = "ErrorTrackerAndroid"
        private const val ERROR_SOURCE_KEY = "error_source"
    }
}