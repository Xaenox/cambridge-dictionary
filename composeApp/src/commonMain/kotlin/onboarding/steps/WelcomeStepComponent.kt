package onboarding.steps

import com.arkivanov.decompose.ComponentContext
import utils.OnOutput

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
    private val onOutput: OnOutput<WelcomeStepComponent.Output>
) : WelcomeStepComponent, ComponentContext by componentContext {

    // Analytics is tracked centrally in OnboardingComponent via onboarding_navigation_clicked

    override fun onNextClicked() {
        onOutput(WelcomeStepComponent.Output.NextClicked)
    }

    override fun onSkipClicked() {
        onOutput(WelcomeStepComponent.Output.SkipClicked)
    }
}