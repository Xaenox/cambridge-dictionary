package notifications

interface NotificationPermissionHandler {
    fun areNotificationsPermissionGranted(): Boolean

    companion object {
        const val PERMISSION_REQUEST_CODE = 123
    }
}
