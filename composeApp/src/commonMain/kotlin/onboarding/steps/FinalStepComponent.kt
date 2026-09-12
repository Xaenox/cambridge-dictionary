package onboarding.steps

import com.arkivanov.decompose.ComponentContext
import utils.OnOutput

interface FinalStepComponent {
    fun onCompleteClicked()
    fun onBackClicked()

    sealed class Output {
        data object CompleteClicked : Output()
        data object BackClicked : Output()
    }
}

class EmptyFinalStepComponent : FinalStepComponent {
    override fun onCompleteClicked() {}

    override fun onBackClicked() {}
}

class DefaultFinalStepComponent(
    componentContext: ComponentContext,
    private val onOutput: OnOutput<FinalStepComponent.Output>
) : FinalStepComponent, ComponentContext by componentContext {

    // Analytics is tracked centrally in OnboardingComponent via onboarding_navigation_clicked

    override fun onCompleteClicked() {
        onOutput(FinalStepComponent.Output.CompleteClicked)
    }

    override fun onBackClicked() {
        onOutput(FinalStepComponent.Output.BackClicked)
    }
}