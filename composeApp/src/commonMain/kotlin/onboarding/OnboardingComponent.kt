package onboarding

import analytics.AnalyticsTracker
import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.*
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.essenty.lifecycle.doOnStop
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import localization.AppStrings
import onboarding.steps.FinalStepComponent
import onboarding.steps.PermissionsStepComponent
import onboarding.steps.WelcomeStepComponent
import settings.SettingsRepository
import utils.*

interface OnboardingComponent : AnalyticsScreenProvider {
    val childStack: Value<ChildStack<*, Child>>
    val progress: Value<OnboardingProgress>
    val navigation: Value<OnboardingNavigation>

    fun nextStep()
    fun previousStep()
    fun skipOnboarding()
    fun completeOnboarding()

    sealed class Child {
        data class Welcome(val component: WelcomeStepComponent) : Child()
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

    private val stackNavigation = StackNavigation<Config>()
    private val onboardingStartTime = Clock.System.now().toEpochMilliseconds()
    private var currentStepStartTime = onboardingStartTime
    private val permissionsGranted = mutableListOf<String>()

    private var cancellation: Cancellation? = null

    init {
        // Track onboarding start
        try {
            analytics.logEvent("onboarding_started")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }

        lifecycle.doOnStart {
            cancellation = childStack.subscribe { stack ->
                val config = stack.active.configuration as Config
                val stepName = getStepName(config)
                val stepIndex = getStepIndex(config)

                try {
                    analytics.logEvent(
                        "onboarding_step_viewed", mapOf(
                            "step_name" to stepName,
                            "step_index" to stepIndex
                        )
                    )
                } catch (e: Exception) {
//                    errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
                }

                currentStepStartTime = Clock.System.now().toEpochMilliseconds()
            }
        }

        lifecycle.doOnStop {
            cancellation?.cancel()
        }
    }

    override val childStack: Value<ChildStack<*, OnboardingComponent.Child>> = childStack(
        source = stackNavigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Welcome,
        handleBackButton = true,
        childFactory = ::createChild
    )

    override val progress: Value<OnboardingProgress> = childStack.map { stack ->
        val currentStepIndex = when (stack.active.configuration) {
            Config.Welcome -> 0
            Config.Permissions -> 1
            Config.Final -> 2
            else -> 0
        }
        OnboardingProgress(currentStepIndex + 1, 3)
    }

    override val navigation: Value<OnboardingNavigation> = childStack.map { stack ->
        createNavigationForConfig(stack.active.configuration as Config)
    }

    override fun nextStep() {
        val currentConfig = childStack.value.active.configuration
        val currentStepName = getStepName(currentConfig as Config)
        val currentStepIndex = getStepIndex(currentConfig)

        // Track step completion before moving to next
        try {
            val completionTime = Clock.System.now().toEpochMilliseconds() - currentStepStartTime
            analytics.logEvent(
                "onboarding_step_completed", mapOf(
                    "step_name" to currentStepName,
                    "step_index" to currentStepIndex,
                    "completion_time" to completionTime
                )
            )

            analytics.logEvent(
                "onboarding_navigation_clicked", mapOf(
                    "button_type" to "next",
                    "current_step" to currentStepName,
                    "action" to "next_step"
                )
            )
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }

        val nextConfig = when (currentConfig) {
            Config.Welcome -> Config.Permissions
            Config.Permissions -> Config.Final
            Config.Final -> {
                completeOnboarding()
                return
            }

            else -> return
        }

        // Validate step transition
        if (validateStepTransition(currentConfig)) {
            stackNavigation.push(nextConfig)
            trackStepChanged(nextConfig)
        }
    }

    override fun previousStep() {
        if (childStack.value.backStack.isNotEmpty()) {
            val currentConfig = childStack.value.active.configuration as Config
            val currentStepName = getStepName(currentConfig)

            try {
                analytics.logEvent(
                    "onboarding_navigation_clicked", mapOf(
                        "button_type" to "back",
                        "current_step" to currentStepName,
                        "action" to "previous_step"
                    )
                )
            } catch (e: Exception) {
                componentScope.launch {
                    errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
                }
            }

            stackNavigation.pop()
        }
    }

    override fun skipOnboarding() {
        val currentConfig = childStack.value.active.configuration as Config
        val currentStepName = getStepName(currentConfig)
        val currentStepIndex = getStepIndex(currentConfig)
        val totalTime = Clock.System.now().toEpochMilliseconds() - onboardingStartTime

        try {
            analytics.logEvent(
                "onboarding_navigation_clicked", mapOf(
                    "button_type" to "skip",
                    "current_step" to currentStepName,
                    "action" to "skip_onboarding"
                )
            )

            analytics.logEvent(
                "onboarding_skipped", mapOf(
                    "current_step" to currentStepName,
                    "step_index" to currentStepIndex,
                    "total_time" to totalTime
                )
            )
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "OnboardingComponent-analytics", showError = false)
            }
        }
        componentScope.safeLaunch(errorHandler = errorHandler) {
            settingsRepository.setOnboardingCompleted(true)
            onOutput(OnboardingComponent.Output.OnboardingSkipped)
        }
    }

    override fun completeOnboarding() {
        val totalTime = Clock.System.now().toEpochMilliseconds() - onboardingStartTime
        val stepsCompleted = 3 // Total number of steps in onboarding

        try {
            analytics.logEvent(
                "onboarding_navigation_clicked", mapOf(
                    "button_type" to "complete",
                    "current_step" to "final",
                    "action" to "complete_onboarding"
                )
            )

            analytics.logEvent(
                "onboarding_completed", mapOf(
                    "total_time" to totalTime,
                    "steps_completed" to stepsCompleted,
                    "permissions_granted" to permissionsGranted.toList()
                )
            )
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


    private fun onPermissionsStepOutput(output: PermissionsStepComponent.Output) {
        when (output) {
            PermissionsStepComponent.Output.NextClicked -> nextStep()
            PermissionsStepComponent.Output.BackClicked -> previousStep()
            PermissionsStepComponent.Output.SkipClicked -> skipOnboarding()
            is PermissionsStepComponent.Output.PermissionGranted -> {
                permissionsGranted.add(output.permissionType)
            }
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
            analytics.logEvent(
                "onboarding_step_changed", mapOf(
                    "step" to getStepName(config),
                    "step_index" to getStepIndex(config)
                )
            )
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
        Config.Permissions -> "permissions"
        Config.Final -> "final"
    }

    private fun getStepIndex(config: Config): Int = when (config) {
        Config.Welcome -> 0
        Config.Permissions -> 1
        Config.Final -> 2
    }

    override fun getScreenName(): String = "onboarding"

    private fun validateStepTransition(fromConfig: Config): Boolean {
        // Add any validation logic here
        // For now, always allow transitions
        return true
    }

    private fun createNavigationForConfig(config: Config): OnboardingNavigation {
        return when (config) {
            Config.Welcome -> OnboardingNavigation(
                leftButton = null,
                centerButton = NavigationButton(
                    text = AppStrings.onboarding.skipButton,
                    action = ::skipOnboarding
                ),
                rightButton = NavigationButton(
                    text = AppStrings.onboarding.tryButton,
                    action = ::nextStep
                )
            )

            Config.Permissions -> OnboardingNavigation(
                leftButton = NavigationButton(
                    text = AppStrings.common.back,
                    action = ::previousStep
                ),
                centerButton = NavigationButton(
                    text = AppStrings.common.skip,
                    action = ::skipOnboarding
                ),
                rightButton = NavigationButton(
                    text = AppStrings.common.next,
                    action = ::nextStep
                )
            )

            Config.Final -> OnboardingNavigation(
                leftButton = null,
                centerButton = NavigationButton(
                    text = AppStrings.common.back,
                    action = ::previousStep
                ),
                rightButton = NavigationButton(
                    text = AppStrings.onboarding.findWordButton,
                    action = ::completeOnboarding
                )
            )
        }
    }

    @Serializable
    private sealed class Config {
        @Serializable
        data object Welcome : Config()


        @Serializable
        data object Permissions : Config()

        @Serializable
        data object Final : Config()
    }
}