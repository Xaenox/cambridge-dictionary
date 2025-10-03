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
import utils.safeLaunch

class NotificationPermissionHandlerImpl(private val activityProvider: ActivityProvider) :
    NotificationPermissionHandler {
    val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override val permissionState: MutableValue<PermissionState> =
        MutableValue(PermissionState.NotRequested)

    override fun areNotificationsPermissionGranted(): Boolean {
        return permissionState.value is PermissionState.Granted
    }

    override suspend fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when (permissionState.value) {
                PermissionState.Granted -> {
                    // Already granted, nothing to do
                    return
                }

                PermissionState.DeniedPermanently -> {
                    // Cannot request again, user must go to settings
                    return
                }

                else -> {
                    // Can request permission
                    activityProvider.getMainActivity()
                        .requestPermission(Manifest.permission.POST_NOTIFICATIONS) {
                            coroutineScope.safeLaunch {
                                if (it) {
                                    permissionState.value = PermissionState.Granted
                                } else {
                                    // Check if we should explain or if it's permanently denied
                                    val activity = activityProvider.getMainActivity()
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
        val activity = activityProvider.getMainActivity()
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", activity.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activity.startActivity(intent)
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
