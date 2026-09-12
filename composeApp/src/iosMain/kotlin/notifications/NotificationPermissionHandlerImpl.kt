package notifications

import com.arkivanov.decompose.value.MutableValue
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UIKit.registerForRemoteNotifications
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import utils.Logger
import kotlin.coroutines.resume

class NotificationPermissionHandlerImpl : NotificationPermissionHandler {

    private companion object {
        const val TAG = "NotificationPermissionHandler"
    }

    override val permissionState: MutableValue<PermissionState> =
        MutableValue(PermissionState.NotRequested)

    override fun areNotificationsPermissionGranted(): Boolean {
        return permissionState.value is PermissionState.Granted
    }

    override suspend fun requestPermission() {
        val currentState = permissionState.value
        if (currentState is PermissionState.Granted || currentState is PermissionState.DeniedPermanently) {
            return
        }

        try {
            val granted = suspendCancellableCoroutine { continuation ->
                val options = UNAuthorizationOptionAlert or
                    UNAuthorizationOptionSound or
                    UNAuthorizationOptionBadge

                UNUserNotificationCenter.currentNotificationCenter()
                    .requestAuthorizationWithOptions(options) { granted, error ->
                        if (error != null) {
                            Logger.e(
                                "Failed to request notification permission: ${error.localizedDescription}",
                                tag = TAG
                            )
                        }
                        if (continuation.isActive) {
                            continuation.resume(granted)
                        }
                    }
            }

            if (granted) {
                permissionState.value = PermissionState.Granted
                dispatch_async(dispatch_get_main_queue()) {
                    UIApplication.sharedApplication.registerForRemoteNotifications()
                }
                Logger.i("Notification permission granted", tag = TAG)
            } else {
                permissionState.value = PermissionState.DeniedPermanently
                Logger.w("Notification permission denied", tag = TAG)
            }
        } catch (e: Exception) {
            Logger.e("Error requesting notification permission", tag = TAG, throwable = e)
            permissionState.value = PermissionState.DeniedPermanently
        }
    }

    override suspend fun openAppSettings() {
        try {
            val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
            if (settingsUrl != null) {
                dispatch_async(dispatch_get_main_queue()) {
                    UIApplication.sharedApplication.openURL(settingsUrl)
                }
                Logger.d("Opened app settings", tag = TAG)
            } else {
                Logger.e("Failed to create settings URL", tag = TAG)
            }
        } catch (e: Exception) {
            Logger.e("Error opening app settings", tag = TAG, throwable = e)
        }
    }

    override suspend fun checkNotificationPermission() {
        try {
            val state = suspendCancellableCoroutine { continuation ->
                UNUserNotificationCenter.currentNotificationCenter()
                    .getNotificationSettingsWithCompletionHandler { settings ->
                        val mappedState = when (settings?.authorizationStatus) {
                            UNAuthorizationStatusAuthorized -> PermissionState.Granted
                            UNAuthorizationStatusDenied -> PermissionState.DeniedPermanently
                            UNAuthorizationStatusNotDetermined -> PermissionState.NotRequested
                            else -> PermissionState.NotRequested
                        }
                        if (continuation.isActive) {
                            continuation.resume(mappedState)
                        }
                    }
            }

            permissionState.value = state
            Logger.d("Notification permission status: $state", tag = TAG)
        } catch (e: Exception) {
            Logger.e("Error checking notification permission", tag = TAG, throwable = e)
        }
    }
}
