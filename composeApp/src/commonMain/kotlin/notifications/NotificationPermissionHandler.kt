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
    suspend fun requestPermission()
    suspend fun openAppSettings()
    suspend fun checkNotificationPermission()
}
