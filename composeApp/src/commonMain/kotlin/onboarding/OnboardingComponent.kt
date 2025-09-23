package onboarding

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.decompose.router.stack.*
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import error.domain.ErrorHandler
import kotlinx.serialization.Serializable
import onboarding.steps.FinalStepComponent
import onboarding.steps.FeaturesStepComponent
import onboarding.steps.PermissionsStepComponent
import onboarding.steps.WelcomeStepComponent
import settings.SettingsRepository
import utils.ComponentFactory
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

interface OnboardingComponent {
    val childStack: Value<ChildStack<*, Child>>
    val progress: Value<OnboardingProgress>

    fun nextStep()
    fun previousStep()
    fun skipOnboarding()
    fun completeOnboarding()

    sealed class Child {
        data class Welcome(val component: WelcomeStepComponent) : Child()
        data class Features(val component: FeaturesStepComponent) : Child()
        data class Permissions(val component: PermissionsStepComponent) : Child()
        data class Final(val component: FinalStepComponent) : Child()
    }

    sealed class Output {
        data object OnboardingCompleted : Output()
        data object OnboardingSkipped : Output()
    }
}

class DefaultOnboardingComponent(
    componentContext: ComponentContext,
    private val componentFactory: ComponentFactory,
    private val analytics: AnalyticsTracker,
    private val settingsRepository: SettingsRepository,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<OnboardingComponent.Output>
) : OnboardingComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()

    override val childStack: Value<ChildStack<*, OnboardingComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Welcome,
        handleBackButton = true,
        childFactory = ::createChild
    )

    override val progress: Value<OnboardingProgress> = childStack.map { stack ->
        val currentStepIndex = when (stack.active.configuration) {
            Config.Welcome -> 0
            Config.Features -> 1
            Config.Permissions -> 2
            Config.Final -> 3
            else -> 0
        }
        OnboardingProgress(currentStepIndex + 1, 4)
    }

    override fun nextStep() {
        val currentConfig = childStack.value.active.configuration
        val nextConfig = when (currentConfig) {
            Config.Welcome -> Config.Features
            Config.Features -> Config.Permissions
            Config.Permissions -> Config.Final
            Config.Final -> {
                completeOnboarding()
                return
            }
            else -> return
        }

        // Validate step transition
        if (validateStepTransition(currentConfig as Config)) {
            navigation.push(nextConfig)
            trackStepChanged(nextConfig)
        }
    }

    override fun previousStep() {
        if (childStack.value.backStack.isNotEmpty()) {
            navigation.pop()
        }
    }

    override fun skipOnboarding() {
        try {
            analytics.logEvent("onboarding_skipped", mapOf(
                "current_step" to getCurrentStepName(),
                "progress_percentage" to progress.value.progressPercentage
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }
        onOutput(OnboardingComponent.Output.OnboardingSkipped)
    }

    override fun completeOnboarding() {
        try {
            analytics.logEvent("onboarding_completed", mapOf(
                "completion_time" to Clock.System.now().toEpochMilliseconds()
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }

        componentScope.safeLaunch(errorHandler = errorHandler) {
            try {
                settingsRepository.setOnboardingCompleted(true)
                onOutput(OnboardingComponent.Output.OnboardingCompleted)
            } catch (e: Exception) {
                componentScope.launch {
                    errorHandler.handle(e, "OnboardingComponent-settings", showError = false)
                }
                // Even if saving fails, proceed to home - onboarding is complete from user perspective
                onOutput(OnboardingComponent.Output.OnboardingCompleted)
            }
        }
    }

    private fun createChild(
        config: Config,
        componentContext: ComponentContext
    ): OnboardingComponent.Child = when (config) {
        Config.Welcome -> OnboardingComponent.Child.Welcome(
            componentFactory.createWelcomeStepComponent(
                componentContext = componentContext,
                onOutput = ::onWelcomeStepOutput
            )
        )
        Config.Features -> OnboardingComponent.Child.Features(
            componentFactory.createFeaturesStepComponent(
                componentContext = componentContext,
                onOutput = ::onFeaturesStepOutput
            )
        )
        Config.Permissions -> OnboardingComponent.Child.Permissions(
            componentFactory.createPermissionsStepComponent(
                componentContext = componentContext,
                onOutput = ::onPermissionsStepOutput
            )
        )
        Config.Final -> OnboardingComponent.Child.Final(
            componentFactory.createFinalStepComponent(
                componentContext = componentContext,
                onOutput = ::onFinalStepOutput
            )
        )
    }

    private fun onWelcomeStepOutput(output: WelcomeStepComponent.Output) {
        when (output) {
            WelcomeStepComponent.Output.NextClicked -> nextStep()
            WelcomeStepComponent.Output.SkipClicked -> skipOnboarding()
        }
    }

    private fun onFeaturesStepOutput(output: FeaturesStepComponent.Output) {
        when (output) {
            FeaturesStepComponent.Output.NextClicked -> nextStep()
            FeaturesStepComponent.Output.BackClicked -> previousStep()
            FeaturesStepComponent.Output.SkipClicked -> skipOnboarding()
        }
    }

    private fun onPermissionsStepOutput(output: PermissionsStepComponent.Output) {
        when (output) {
            PermissionsStepComponent.Output.NextClicked -> nextStep()
            PermissionsStepComponent.Output.BackClicked -> previousStep()
            PermissionsStepComponent.Output.SkipClicked -> skipOnboarding()
        }
    }

    private fun onFinalStepOutput(output: FinalStepComponent.Output) {
        when (output) {
            FinalStepComponent.Output.CompleteClicked -> completeOnboarding()
            FinalStepComponent.Output.BackClicked -> previousStep()
        }
    }

    private fun trackStepChanged(config: Config) {
        try {
            analytics.logEvent("onboarding_step_changed", mapOf(
                "step" to getStepName(config),
                "step_index" to getStepIndex(config)
            ))
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }
    }

    private fun getCurrentStepName(): String {
        return getStepName(childStack.value.active.configuration as Config)
    }

    private fun getStepName(config: Config): String = when (config) {
        Config.Welcome -> "welcome"
        Config.Features -> "features"
        Config.Permissions -> "permissions"
        Config.Final -> "final"
        else -> "unknown"
    }

    private fun getStepIndex(config: Config): Int = when (config) {
        Config.Welcome -> 0
        Config.Features -> 1
        Config.Permissions -> 2
        Config.Final -> 3
        else -> 0
    }

    private fun validateStepTransition(fromConfig: Config): Boolean {
        // Add any validation logic here
        // For now, always allow transitions
        return true
    }

    @Serializable
    private sealed class Config {
        @Serializable
        data object Welcome : Config()

        @Serializable
        data object Features : Config()

        @Serializable
        data object Permissions : Config()

        @Serializable
        data object Final : Config()
    }
}