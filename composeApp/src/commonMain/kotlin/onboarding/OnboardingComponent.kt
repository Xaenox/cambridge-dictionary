package onboarding

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.decompose.value.update
import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.arkivanov.essenty.lifecycle.doOnStart
import com.arkivanov.essenty.lifecycle.doOnStop
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import localization.AppStrings
import onboarding.steps.FinalStepComponent
import onboarding.steps.PermissionsStepComponent
import onboarding.steps.TrySearchStepComponent
import onboarding.steps.WelcomeStepComponent
import settings.SettingsRepository
import utils.AnalyticsScreenProvider
import utils.ComponentFactory
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch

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
        data class TrySearch(val component: TrySearchStepComponent) : Child()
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
    private var isCompleted = false
    private var isSkipped = false

    // Track completed steps count dynamically
    private var completedStepsCount = 0

    // Track last viewed step to prevent duplicate step_viewed events
    private var lastTrackedStepIndex = -1

    private var cancellation: Cancellation? = null
    private var trySearchCanContinueCancellation: Cancellation? = null

    init {
        // Track onboarding start
        AnalyticsEvents.trackOnboardingStarted(analytics)

        lifecycle.doOnStart {
            cancellation = childStack.subscribe { stack ->
                val config = stack.active.configuration as Config
                val stepName = getStepName(config)
                val stepIndex = getStepIndex(config)

                // Only track step_viewed if step changed (prevents duplicates on lifecycle events)
                if (stepIndex != lastTrackedStepIndex) {
                    AnalyticsEvents.trackOnboardingStepViewed(analytics, stepName, stepIndex)
                    lastTrackedStepIndex = stepIndex
                }

                currentStepStartTime = Clock.System.now().toEpochMilliseconds()

                // Update navigation for the current step
                updateNavigationForCurrentStep()
            }
        }

        lifecycle.doOnStop {
            cancellation?.cancel()
            trySearchCanContinueCancellation?.cancel()
        }

        // Track abandoned when component is destroyed without completing
        lifecycle.doOnDestroy {
            if (!isCompleted && !isSkipped) {
                val currentConfig = childStack.value.active.configuration as Config
                val currentStepName = getStepName(currentConfig)
                val currentStepIndex = getStepIndex(currentConfig)
                val totalTime = Clock.System.now().toEpochMilliseconds() - onboardingStartTime

                AnalyticsEvents.trackOnboardingAbandoned(
                    analytics,
                    currentStepName,
                    currentStepIndex,
                    totalTime
                )
            }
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
            Config.TrySearch -> 1
            Config.Permissions -> 2
            Config.Final -> 3
            else -> 0
        }
        OnboardingProgress(currentStepIndex + 1, 4)
    }

    private val _navigation = MutableValue(createNavigationForConfig(Config.Welcome))
    override val navigation: Value<OnboardingNavigation> = _navigation

    override fun nextStep() {
        val currentConfig = childStack.value.active.configuration
        val currentStepName = getStepName(currentConfig as Config)
        val currentStepIndex = getStepIndex(currentConfig)

        // Track step completion before moving to next
        val completionTime = Clock.System.now().toEpochMilliseconds() - currentStepStartTime
        AnalyticsEvents.trackOnboardingStepCompleted(
            analytics,
            currentStepName,
            currentStepIndex,
            completionTime
        )
        AnalyticsEvents.trackOnboardingNavigationClicked(
            analytics,
            "next",
            currentStepName,
            "next_step"
        )

        // Increment completed steps counter
        completedStepsCount++

        val nextConfig = when (currentConfig) {
            Config.Welcome -> Config.TrySearch
            Config.TrySearch -> Config.Permissions
            Config.Permissions -> Config.Final
            Config.Final -> {
                completeOnboarding()
                return
            }
        }

        stackNavigation.push(nextConfig)
    }

    override fun previousStep() {
        if (childStack.value.backStack.isNotEmpty()) {
            val currentConfig = childStack.value.active.configuration as Config
            val currentStepName = getStepName(currentConfig)

            // Track exit for try_search when going back
            if (currentConfig == Config.TrySearch) {
                val currentChild = childStack.value.active.instance
                if (currentChild is OnboardingComponent.Child.TrySearch) {
                    val timeOnStep = Clock.System.now().toEpochMilliseconds() - currentStepStartTime
                    AnalyticsEvents.trackOnboardingTrySearchExit(
                        analytics = analytics,
                        entryId = currentChild.component.entryId,
                        exitReason = "back",
                        timeOnStepMs = timeOnStep
                    )
                }
            }

            AnalyticsEvents.trackOnboardingNavigationClicked(
                analytics,
                "back",
                currentStepName,
                "previous_step"
            )

            stackNavigation.pop()
        }
    }

    override fun skipOnboarding() {
        val currentConfig = childStack.value.active.configuration as Config
        val currentStepName = getStepName(currentConfig)
        val currentStepIndex = getStepIndex(currentConfig)
        val totalTime = Clock.System.now().toEpochMilliseconds() - onboardingStartTime

        isSkipped = true

        // Track exit for try_search when skipping via navigation bar
        if (currentConfig == Config.TrySearch) {
            val currentChild = childStack.value.active.instance
            if (currentChild is OnboardingComponent.Child.TrySearch) {
                val timeOnStep = Clock.System.now().toEpochMilliseconds() - currentStepStartTime
                AnalyticsEvents.trackOnboardingTrySearchExit(
                    analytics = analytics,
                    entryId = currentChild.component.entryId,
                    exitReason = "skip",
                    timeOnStepMs = timeOnStep
                )
            }
        }

        AnalyticsEvents.trackOnboardingNavigationClicked(
            analytics,
            "skip",
            currentStepName,
            "skip_onboarding"
        )
        AnalyticsEvents.trackOnboardingSkipped(
            analytics,
            currentStepName,
            currentStepIndex,
            totalTime
        )

        componentScope.safeLaunch(errorHandler = errorHandler) {
            settingsRepository.setOnboardingCompleted(true)
            onOutput(OnboardingComponent.Output.OnboardingSkipped)
        }
    }

    override fun completeOnboarding() {
        val totalTime = Clock.System.now().toEpochMilliseconds() - onboardingStartTime
        // Count the final step as completed (+1 for the current final step)
        val stepsCompleted = completedStepsCount + 1

        isCompleted = true

        AnalyticsEvents.trackOnboardingNavigationClicked(
            analytics,
            "complete",
            "final",
            "complete_onboarding"
        )
        AnalyticsEvents.trackOnboardingCompleted(
            analytics,
            totalTime,
            stepsCompleted,
            permissionsGranted.toList()
        )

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

        Config.TrySearch -> OnboardingComponent.Child.TrySearch(
            componentFactory.createTrySearchStepComponent(
                componentContext = componentContext,
                onOutput = ::onTrySearchStepOutput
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

    private fun onTrySearchStepOutput(output: TrySearchStepComponent.Output) {
        when (output) {
            is TrySearchStepComponent.Output.SearchCompleted -> {
                AnalyticsEvents.trackOnboardingTrySearchExit(
                    analytics = analytics,
                    entryId = output.entryId,
                    exitReason = "next",
                    timeOnStepMs = output.timeOnStepMs
                )
                AnalyticsEvents.trackOnboardingTrySearchCompleted(
                    analytics = analytics,
                    word = output.word,
                    method = output.method,
                    suggestionPosition = output.suggestionPosition,
                    timeOnStepMs = output.timeOnStepMs
                )
                nextStep()
            }

            is TrySearchStepComponent.Output.SkipClicked -> {
                AnalyticsEvents.trackOnboardingTrySearchExit(
                    analytics = analytics,
                    entryId = output.entryId,
                    exitReason = "skip",
                    timeOnStepMs = output.timeOnStepMs
                )
                AnalyticsEvents.trackOnboardingTrySearchSkipped(analytics, output.timeOnStepMs)
                nextStep()
            }

            TrySearchStepComponent.Output.ContinueClicked -> nextStep()
        }
    }

    private fun onFinalStepOutput(output: FinalStepComponent.Output) {
        when (output) {
            FinalStepComponent.Output.CompleteClicked -> completeOnboarding()
            FinalStepComponent.Output.BackClicked -> previousStep()
        }
    }

    private fun getStepName(config: Config): String = when (config) {
        Config.Welcome -> "welcome"
        Config.Permissions -> "permissions"
        Config.TrySearch -> "try_search"
        Config.Final -> "final"
    }

    private fun getStepIndex(config: Config): Int = when (config) {
        Config.Welcome -> 0
        Config.TrySearch -> 1
        Config.Permissions -> 2
        Config.Final -> 3
    }

    override fun getScreenName(): String = "onboarding"

    private fun updateNavigationForCurrentStep() {
        // Cancel previous TrySearch subscription
        trySearchCanContinueCancellation?.cancel()
        trySearchCanContinueCancellation = null

        val currentChild = childStack.value.active.instance
        val config = childStack.value.active.configuration as Config

        if (currentChild is OnboardingComponent.Child.TrySearch) {
            // Subscribe to canContinue changes for TrySearch step
            trySearchCanContinueCancellation =
                currentChild.component.canContinue.subscribe { canContinue ->
                    _navigation.update {
                        createNavigationForConfig(
                            config,
                            trySearchCanContinue = canContinue
                        )
                    }
                }
        } else {
            _navigation.update { createNavigationForConfig(config) }
        }
    }

    private fun onTrySearchContinueClicked() {
        val currentChild = childStack.value.active.instance
        if (currentChild is OnboardingComponent.Child.TrySearch) {
            currentChild.component.onContinueClicked()
        }
    }

    private fun createNavigationForConfig(
        config: Config,
        trySearchCanContinue: Boolean = false
    ): OnboardingNavigation {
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

            Config.TrySearch -> OnboardingNavigation(
                leftButton = NavigationButton(
                    text = AppStrings.common.back,
                    action = ::previousStep
                ),
                centerButton = NavigationButton(
                    text = AppStrings.common.skip,
                    action = ::skipOnboarding
                ),
                rightButton = if (trySearchCanContinue) NavigationButton(
                    text = AppStrings.common.next,
                    action = ::onTrySearchContinueClicked
                ) else null
            )

            Config.Final -> OnboardingNavigation(
                leftButton = NavigationButton(
                    text = AppStrings.common.back,
                    action = ::previousStep
                ),
                centerButton = null, // No Skip on final step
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
        data object TrySearch : Config()

        @Serializable
        data object Final : Config()
    }
}