package notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat
import com.arkivanov.decompose.value.MutableValue
import dev.xaenox.dictionary.ActivityProvider

class NotificationPermissionHandlerImpl(private val activityProvider: ActivityProvider) :
    NotificationPermissionHandler {
    override val permissionState: MutableValue<PermissionState> =
        MutableValue(PermissionState.NotRequested)

    override fun areNotificationsPermissionGranted(): Boolean {
        return permissionState.value is PermissionState.Granted
    }

    override suspend fun requestPermission() {
        if (permissionState.value != PermissionState.Granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activityProvider.getMainActivity()
                .requestPermission(Manifest.permission.POST_NOTIFICATIONS) {
                    if (it) {
                        permissionState.value = PermissionState.Granted
                    } else {
                        permissionState.value = PermissionState.DeniedPermanently
                    }
                }
        } else {
            permissionState.value = PermissionState.Granted
        }
    }

    override suspend fun checkNotificationPermission() {
        val state = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    activityProvider.getMainActivity().applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    PermissionState.Granted
                }

                shouldShowRequestPermissionRationale(
                    activityProvider.getMainActivity(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) -> {
                    PermissionState.ShouldExplain
                }

                else -> {
                    PermissionState.NotRequested
                }
            }
        } else {
            PermissionState.Granted
        }

        permissionState.value = state
    }
}
