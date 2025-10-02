package onboarding.steps

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import utils.OnOutput
import utils.componentScope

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
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<FinalStepComponent.Output>
) : FinalStepComponent, ComponentContext by componentContext {

    override fun onCompleteClicked() {
        try {
            analytics.logEvent("onboarding_final_complete_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "FinalStepComponent", showError = false)
            }
        }
        onOutput(FinalStepComponent.Output.CompleteClicked)
    }

    override fun onBackClicked() {
        try {
            analytics.logEvent("onboarding_final_back_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "FinalStepComponent", showError = false)
            }
        }
        onOutput(FinalStepComponent.Output.BackClicked)
    }
}