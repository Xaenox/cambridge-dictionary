package onboarding.steps

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import onboarding.OnboardingFeature
import utils.OnOutput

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

    // Analytics for navigation is tracked centrally in OnboardingComponent via onboarding_navigation_clicked

    override fun onNextClicked() {
        onOutput(FeaturesStepComponent.Output.NextClicked)
    }

    override fun onBackClicked() {
        onOutput(FeaturesStepComponent.Output.BackClicked)
    }

    override fun onSkipClicked() {
        onOutput(FeaturesStepComponent.Output.SkipClicked)
    }
}