package onboarding.steps

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import utils.OnOutput
import utils.componentScope

interface WelcomeStepComponent {
    fun onNextClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object SkipClicked : Output()
    }
}

class DefaultWelcomeStepComponent(
    componentContext: ComponentContext,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<WelcomeStepComponent.Output>
) : WelcomeStepComponent, ComponentContext by componentContext {

    override fun onNextClicked() {
        try {
            analytics.logEvent("onboarding_welcome_next_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "WelcomeStepComponent", showError = false)
            }
        }
        onOutput(WelcomeStepComponent.Output.NextClicked)
    }

    override fun onSkipClicked() {
        try {
            analytics.logEvent("onboarding_welcome_skip_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "WelcomeStepComponent", showError = false)
            }
        }
        onOutput(WelcomeStepComponent.Output.SkipClicked)
    }
}