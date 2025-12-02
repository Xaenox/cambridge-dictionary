package onboarding

import kotlinx.serialization.Serializable
import localization.StringDesc
import notifications.PermissionState

// TODO: maybe deprecated
@Serializable
sealed class OnboardingStep {
    @Serializable
    data object Welcome : OnboardingStep()

    @Serializable
    data object Features : OnboardingStep()

    @Serializable
    data object Permissions : OnboardingStep()

    @Serializable
    data object Final : OnboardingStep()
}

data class OnboardingFeature(
    val title: String,
    val description: String,
    val iconResName: String? = null
)

data class OnboardingProgress(
    val currentStep: Int,
    val totalSteps: Int
) {
    val progressPercentage: Float = if (totalSteps > 0) currentStep.toFloat() / totalSteps else 0f
}

data class PermissionItem(
    val title: StringDesc,
    val description: StringDesc,
    val emoji: String,
    val permissionType: PermissionType,
    val isRequired: Boolean = false,
    val isGranted: Boolean = false,
    val permissionState: PermissionState = PermissionState.NotRequested
) {
    enum class PermissionType(val text: String) {
        Notifications("notification"), Internet("internet");
    }
}

data class NavigationButton(
    val text: StringDesc,
    val isVisible: Boolean = true,
    val isEnabled: Boolean = true,
    val action: () -> Unit
)

data class OnboardingNavigation(
    val leftButton: NavigationButton? = null,
    val centerButton: NavigationButton? = null,
    val rightButton: NavigationButton? = null
)