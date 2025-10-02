package onboarding.steps

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import notifications.NotificationPermissionHandler
import notifications.PermissionState
import onboarding.PermissionItem
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import kotlinx.coroutines.launch

interface PermissionsStepComponent {
    val permissions: Value<List<PermissionItem>>

    fun onPermissionRequested(permission: PermissionItem)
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
                title = "🔔 Уведомления",
                description = "Напомним повторить слова",
                isRequired = false,
                isGranted = false
            ),
            PermissionItem(
                title = "🌐 Интернет",
                description = "Доступ к полной базе Cambridge",
                isRequired = true,
                isGranted = true
            )
        )
    )
    override val permissions: Value<List<PermissionItem>> = _permissions

    init {
        // Подписываемся на изменения состояния разрешений
        componentScope.launch {
            // Мониторим изменения разрешений через Value
            val currentState = permissionHandler.permissionState.value
            updateNotificationPermissionState(currentState)
        }

        // Проверяем текущее состояние разрешений
        componentScope.safeLaunch(errorHandler = errorHandler) {
            permissionHandler.checkNotificationPermission()
        }
    }

    override fun onPermissionRequested(permission: PermissionItem) {
        val permissionType = when (permission.title) {
            "🔔 Уведомления" -> "notifications"
            "🌐 Интернет" -> "internet"
            else -> permission.title.lowercase()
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

        when (permission.title) {
            "🔔 Уведомления" -> {
                // Запрашиваем реальное разрешение на уведомления
                componentScope.safeLaunch(errorHandler = errorHandler) {
                    permissionHandler.requestPermission()
                }
            }
            else -> {
                // Для других разрешений (например, Интернет) просто обновляем состояние
                val updatedPermissions = _permissions.value.map { item ->
                    if (item.title == permission.title) {
                        item.copy(isGranted = true)
                    } else {
                        item
                    }
                }
                _permissions.value = updatedPermissions

                // Track and notify for internet permission
                if (permission.title == "🌐 Интернет") {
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

    private fun updateNotificationPermissionState(state: PermissionState) {
        val isGranted = state is PermissionState.Granted
        val permission = _permissions.value.find { it.title == "🔔 Уведомления" }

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
            if (permission.title == "🔔 Уведомления") {
                permission.copy(isGranted = isGranted)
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