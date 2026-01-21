package notifications

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale
import androidx.core.content.ContextCompat
import com.arkivanov.decompose.value.MutableValue
import dev.xaenox.dictionary.ActivityProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import utils.Logger
import utils.safeLaunch

class NotificationPermissionHandlerImpl(private val activityProvider: ActivityProvider) :
    NotificationPermissionHandler {
    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        private const val TAG = "NotificationPermissionHandler"
    }

    override val permissionState: MutableValue<PermissionState> =
        MutableValue(PermissionState.NotRequested)

    override fun areNotificationsPermissionGranted(): Boolean {
        return permissionState.value is PermissionState.Granted
    }

    override suspend fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when (permissionState.value) {
                PermissionState.Granted, PermissionState.DeniedPermanently -> {
                    // Already granted or permanently denied, nothing to do
                    return
                }

                else -> {
                    // Get activity once and reuse it
                    val activityResult = activityProvider.getMainActivity()
                    if (activityResult.isFailure) {
                        Logger.e("Activity not available for permission request", TAG)
                        return
                    }
                    val activity = activityResult.getOrThrow()

                    // Request permission using cached activity reference
                    activity.requestPermission(Manifest.permission.POST_NOTIFICATIONS) { isGranted ->
                        coroutineScope.safeLaunch {
                            if (isGranted) {
                                permissionState.value = PermissionState.Granted
                            } else {
                                // Use the same activity instance for rationale check
                                val shouldExplain = shouldShowRequestPermissionRationale(
                                    activity,
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                                permissionState.value = if (shouldExplain) {
                                    PermissionState.ShouldExplain
                                } else {
                                    PermissionState.DeniedPermanently
                                }
                            }
                        }
                    }
                }
            }
        } else {
            permissionState.value = PermissionState.Granted
        }
    }

    override suspend fun openAppSettings() {
        val activityResult = activityProvider.getMainActivity()
        if (activityResult.isFailure) {
            Logger.e("Activity not available to open app settings", TAG)
            return
        }
        val activity = activityResult.getOrThrow()

        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", activity.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activity.startActivity(intent)
    }

    override suspend fun checkNotificationPermission() {
        val state = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activityResult = activityProvider.getMainActivity()
            if (activityResult.isFailure) {
                Logger.e("Activity not available to check notification permission", TAG)
                PermissionState.NotRequested
            } else {
                val activity = activityResult.getOrThrow()
                when {
                    ContextCompat.checkSelfPermission(
                        activity.applicationContext,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        PermissionState.Granted
                    }

                    shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) -> {
                        PermissionState.ShouldExplain
                    }

                    else -> {
                        PermissionState.NotRequested
                    }
                }
            }
        } else {
            PermissionState.Granted
        }

        permissionState.value = state
    }
}
