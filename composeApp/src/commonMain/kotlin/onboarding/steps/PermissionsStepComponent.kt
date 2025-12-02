package onboarding.steps

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.essenty.lifecycle.doOnStop
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import localization.AppStrings
import notifications.NotificationPermissionHandler
import notifications.PermissionState
import onboarding.PermissionItem
import utils.Logger
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface PermissionsStepComponent {
    val permissions: Value<List<PermissionItem>>
    val notificationPermissionRequested: Value<Boolean>

    fun onPermissionRequested(permission: PermissionItem)
    fun onOpenSettingsClicked(permission: PermissionItem)
    fun onNextClicked()
    fun onBackClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object BackClicked : Output()
        data object SkipClicked : Output()
        data class PermissionGranted(val permissionType: String) : Output()
    }
}

class DefaultPermissionsStepComponent(
    componentContext: ComponentContext,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val permissionHandler: NotificationPermissionHandler,
    private val onOutput: OnOutput<PermissionsStepComponent.Output>
) : PermissionsStepComponent, ComponentContext by componentContext {

    private val _permissions = MutableValue(
        listOf(
            PermissionItem(
                title = AppStrings.onboarding.permissionNotificationsTitle,
                description = AppStrings.onboarding.permissionNotificationsDesc,
                emoji = "\uD83D\uDD14 ",
                permissionType = PermissionItem.PermissionType.Notifications,
                isRequired = false,
                isGranted = false,
                permissionState = PermissionState.NotRequested
            ),
            PermissionItem(
                title = AppStrings.onboarding.permissionInternetTitle,
                description = AppStrings.onboarding.permissionInternetDesc,
                emoji = "\uD83C\uDF10 ",
                permissionType = PermissionItem.PermissionType.Internet,
                isRequired = true,
                isGranted = true,
                permissionState = PermissionState.Granted
            )
        )
    )
    override val permissions: Value<List<PermissionItem>> = _permissions

    override val notificationPermissionRequested: MutableValue<Boolean> = MutableValue(false)

    private var permissionStateSubscription: kotlinx.coroutines.Job? = null

    init {
        // Check current permission state on initialization
        componentScope.safeLaunch(errorHandler = errorHandler) {
            permissionHandler.checkNotificationPermission()
        }

        lifecycle.doOnStart {
            // Re-check permission state when component becomes active (e.g., returning from settings)
            componentScope.safeLaunch(errorHandler = errorHandler) {
                permissionHandler.checkNotificationPermission()
            }

            // Subscribe to permission state changes
            permissionStateSubscription = componentScope.launch {
                permissionHandler.permissionState.subscribe { state ->
                    updateNotificationPermissionState(state)
                }
            }
        }

        lifecycle.doOnStop {
            permissionStateSubscription?.cancel()
        }
    }

    override fun onPermissionRequested(permission: PermissionItem) {
        try {
            analytics.logEvent("onboarding_permission_requested", mapOf(
                "permission_type" to permission.permissionType.text,
                "is_required" to permission.isRequired
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }

        when(permission.permissionType) {
            PermissionItem.PermissionType.Notifications -> {
                componentScope.safeLaunch(errorHandler = errorHandler) {
                    notificationPermissionRequested.value = true
                    permissionHandler.requestPermission()
                }
            }
            PermissionItem.PermissionType.Internet -> {
                val updatedPermissions = _permissions.value.map { item ->
                    if (item.title == permission.title) {
                        item.copy(isGranted = true)
                    } else {
                        item
                    }
                }
                _permissions.value = updatedPermissions

                // Track and notify for internet permission
//                if (permission.emoji.startsWith("🌐")) {
//                    try {
//                        analytics.logEvent("onboarding_permission_granted", mapOf(
//                            "permission_type" to "internet",
//                            "is_required" to permission.isRequired
//                        ))
//                        onOutput(PermissionsStepComponent.Output.PermissionGranted("internet"))
//                    } catch (e: Exception) {
//                        componentScope.launch {
//                            errorHandler.handle(e, "PermissionsStepComponent", showError = false)
//                        }
//                    }
//                }
            }
        }
    }

    override fun onOpenSettingsClicked(permission: PermissionItem) {
        try {
            analytics.logEvent("onboarding_permission_settings_opened", mapOf(
                "permission_type" to permission.permissionType.text
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }

        componentScope.safeLaunch(errorHandler = errorHandler) {
            permissionHandler.openAppSettings()
        }
    }

    private fun updateNotificationPermissionState(state: PermissionState) {
        val isGranted = state is PermissionState.Granted
        val permission = _permissions.value.find { it.permissionType == PermissionItem.PermissionType.Notifications }

        // Track permission granted/denied if state changed
        if (permission != null && permission.isGranted != isGranted) {
            try {
                val eventName = if (isGranted) "onboarding_permission_granted" else "onboarding_permission_denied"
                analytics.logEvent(eventName, mapOf(
                    "permission_type" to "notifications",
                    "is_required" to permission.isRequired
                ))

                // Notify parent component if permission was granted
                if (isGranted) {
                    onOutput(PermissionsStepComponent.Output.PermissionGranted("notifications"))
                }
            } catch (e: Exception) {
                componentScope.launch {
                    errorHandler.handle(e, "PermissionsStepComponent", showError = false)
                }
            }
        }

        val updatedPermissions = _permissions.value.map { permission ->
            if (permission.permissionType == PermissionItem.PermissionType.Notifications) {
                permission.copy(isGranted = isGranted, permissionState = state)
            } else {
                permission
            }
        }
        _permissions.value = updatedPermissions
    }

    /**
     * Try requesting notification permission if it hasn't been requested yet.
     * @return true if permission was requested, false otherwise
     */
    private fun tryRequestPermission(): Boolean {
        Logger.d("tryRequestPermission: ${notificationPermissionRequested.value}")
        val permission = _permissions.value.find { it.permissionType == PermissionItem.PermissionType.Notifications } ?: return false
        if (permission.isGranted || notificationPermissionRequested.value) return false

        Logger.d("tryRequestPermission: permission not granted, requesting")
        onPermissionRequested(permission)
        return true
    }

    // Doesn't used
    override fun onNextClicked() {
        if (tryRequestPermission()) {
            Logger.d("onNextClicked: permission not granted, skipping")
            return
        }

        try {
            analytics.logEvent("onboarding_permissions_next_clicked", mapOf(
                "granted_permissions" to permissions.value.filter { it.isGranted }.map { it.title }
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }
        onOutput(PermissionsStepComponent.Output.NextClicked)
    }

    override fun onBackClicked() {
        try {
            analytics.logEvent("onboarding_permissions_back_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }
        onOutput(PermissionsStepComponent.Output.BackClicked)
    }

    override fun onSkipClicked() {
        try {
            analytics.logEvent("onboarding_permissions_skip_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }
        onOutput(PermissionsStepComponent.Output.SkipClicked)
    }
}