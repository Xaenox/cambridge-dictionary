package onboarding.steps

import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import kotlinx.coroutines.launch
import onboarding.OnboardingFeature
import utils.OnOutput
import utils.componentScope

interface FeaturesStepComponent {
    val features: Value<List<OnboardingFeature>>

    fun onNextClicked()
    fun onBackClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object BackClicked : Output()
        data object SkipClicked : Output()
    }
}

class DefaultFeaturesStepComponent(
    componentContext: ComponentContext,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<FeaturesStepComponent.Output>
) : FeaturesStepComponent, ComponentContext by componentContext {

    private val _features = MutableValue(
        listOf(
            OnboardingFeature(
                title = "🎯 Официальные определения",
                description = "Проверенные Cambridge University"
            ),
            OnboardingFeature(
                title = "🔊 Правильное произношение",
                description = "Настоящий британский или американский акцент"
            ),
            OnboardingFeature(
                title = "❤️ Персональная коллекция",
                description = "Ваши слова всегда под рукой"
            )
        )
    )
    override val features: Value<List<OnboardingFeature>> = _features

    override fun onNextClicked() {
        try {
            analytics.logEvent("onboarding_features_next_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "FeaturesStepComponent", showError = false)
            }
        }
        onOutput(FeaturesStepComponent.Output.NextClicked)
    }

    override fun onBackClicked() {
        try {
            analytics.logEvent("onboarding_features_back_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "FeaturesStepComponent", showError = false)
            }
        }
        onOutput(FeaturesStepComponent.Output.BackClicked)
    }

    override fun onSkipClicked() {
        try {
            analytics.logEvent("onboarding_features_skip_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "FeaturesStepComponent", showError = false)
            }
        }
        onOutput(FeaturesStepComponent.Output.SkipClicked)
    }
}