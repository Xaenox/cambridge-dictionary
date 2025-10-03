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
import localization.String
import notifications.NotificationPermissionHandler
import notifications.PermissionState
import onboarding.PermissionItem
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

interface PermissionsStepComponent {
    val permissions: Value<List<PermissionItem>>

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
                isRequired = false,
                isGranted = false,
                permissionState = PermissionState.NotRequested
            ),
            PermissionItem(
                title = AppStrings.onboarding.permissionInternetTitle,
                description = AppStrings.onboarding.permissionInternetDesc,
                emoji = "\uD83C\uDF10 ",
                isRequired = true,
                isGranted = true,
                permissionState = PermissionState.Granted
            )
        )
    )
    override val permissions: Value<List<PermissionItem>> = _permissions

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
        val permissionType = when {
            permission.emoji.startsWith("🔔") -> "notifications"
            permission.emoji.startsWith("🌐") -> "internet"
            else -> permission.title.toString().lowercase()
        }

        try {
            analytics.logEvent("onboarding_permission_requested", mapOf(
                "permission_type" to permissionType,
                "is_required" to permission.isRequired
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }

        when {
            permission.emoji.startsWith("🔔") -> {
                // Request actual notification permission
                componentScope.safeLaunch(errorHandler = errorHandler) {
                    permissionHandler.requestPermission()
                }
            }
            else -> {
                // For other permissions (e.g., Internet) just update state
                val updatedPermissions = _permissions.value.map { item ->
                    if (item.title == permission.title) {
                        item.copy(isGranted = true)
                    } else {
                        item
                    }
                }
                _permissions.value = updatedPermissions

                // Track and notify for internet permission
                if (permission.emoji.startsWith("🌐")) {
                    try {
                        analytics.logEvent("onboarding_permission_granted", mapOf(
                            "permission_type" to "internet",
                            "is_required" to permission.isRequired
                        ))
                        onOutput(PermissionsStepComponent.Output.PermissionGranted("internet"))
                    } catch (e: Exception) {
                        componentScope.launch {
                            errorHandler.handle(e, "PermissionsStepComponent", showError = false)
                        }
                    }
                }
            }
        }
    }

    override fun onOpenSettingsClicked(permission: PermissionItem) {
        try {
            analytics.logEvent("onboarding_permission_settings_opened", mapOf(
                "permission_type" to if (permission.emoji.startsWith("🔔")) "notifications" else "unknown"
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "PermissionsStepComponent", showError = false)
            }
        }

        componentScope.safeLaunch(errorHandler = errorHandler) {
            // Only handle notifications for now since internet doesn't need settings
            if (permission.emoji.startsWith("🔔")) {
                permissionHandler.openAppSettings()
            }
        }
    }

    private fun updateNotificationPermissionState(state: PermissionState) {
        val isGranted = state is PermissionState.Granted
        val permission = _permissions.value.find { it.emoji.startsWith("🔔") }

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
            if (permission.emoji.startsWith("🔔")) {
                permission.copy(isGranted = isGranted, permissionState = state)
            } else {
                permission
            }
        }
        _permissions.value = updatedPermissions
    }

    override fun onNextClicked() {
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