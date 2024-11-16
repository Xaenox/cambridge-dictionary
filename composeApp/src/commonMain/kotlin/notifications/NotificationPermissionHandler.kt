package notifications

import com.arkivanov.decompose.value.Value

sealed interface PermissionState {
    data object Granted : PermissionState
    data object NotRequested : PermissionState
    data object ShouldExplain : PermissionState
    data object DeniedPermanently : PermissionState
}

interface NotificationPermissionHandler {
    val permissionState: Value<PermissionState>
    fun areNotificationsPermissionGranted(): Boolean
    fun requestPermission()

    companion object {
        const val PERMISSION_REQUEST_CODE = 123
    }

    fun checkNotificationPermission()
}
