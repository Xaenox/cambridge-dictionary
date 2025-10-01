@file:OptIn(ExperimentalSharedTransitionApi::class)
package onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import onboarding.steps.FinalStepContent
import onboarding.steps.FeaturesStepContent
import onboarding.steps.PermissionsStepContent
import onboarding.steps.WelcomeStepContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.MaterialTheme
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import onboarding.steps.FeaturesStepComponent
import onboarding.steps.FinalStepComponent
import onboarding.steps.PermissionsStepComponent
import onboarding.steps.WelcomeStepComponent
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun OnboardingContent(
    component: OnboardingComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val progress = component.progress.subscribeAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            OnboardingProgressBar(
                progress = progress.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Children(
                stack = component.childStack,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                animation = stackAnimation(slide())
            ) { child ->
                when (val instance = child.instance) {
                    is OnboardingComponent.Child.Welcome -> WelcomeStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize(),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )

                    is OnboardingComponent.Child.Features -> FeaturesStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize(),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )

                    is OnboardingComponent.Child.Permissions -> PermissionsStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize(),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )

                    is OnboardingComponent.Child.Final -> FinalStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize(),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
        }

        OnboardingNavigationButtons(
            component = component,
            progress = progress.value,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
private fun OnboardingProgressBar(
    progress: OnboardingProgress,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${progress.currentStep}/${progress.totalSteps}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress.progressPercentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
private fun OnboardingNavigationButtons(
    component: OnboardingComponent,
    progress: OnboardingProgress,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (progress.currentStep > 1) {
            TextButton(
                onClick = component::previousStep
            ) {
                Text("Назад")
            }
        } else {
            Spacer(modifier = Modifier.width(80.dp))
        }

        if (progress.currentStep < progress.totalSteps) {
            TextButton(
                onClick = component::skipOnboarding
            ) {
                Text("Пропустить")
            }
        } else {
            Spacer(modifier = Modifier.width(80.dp))
        }

        if (progress.currentStep < progress.totalSteps) {
            Button(
                onClick = component::nextStep
            ) {
                Text(if (progress.currentStep == 1) "Начать" else "Далее")
            }
        } else {
            Button(
                onClick = component::completeOnboarding
            ) {
                Text("Начать изучение")
            }
        }
    }
}

// Превью: добро пожаловать, фичи, разрешения, финальный шаг

// --- Фейковая реализация для превью ---

private class PreviewOnboardingComponent(
    initialStep: OnboardingComponent.Child,
    current: Int,
    total: Int
) : OnboardingComponent {
    override val progress = MutableValue(
        OnboardingProgress(
            currentStep = current,
            totalSteps = total,
        )
    )

    override val childStack = MutableValue(
        ChildStack<Any, OnboardingComponent.Child>(
            configuration = object : Any() {},
            instance = initialStep,
        )
    )

    override fun previousStep() {}
    override fun nextStep() {}
    override fun skipOnboarding() {}
    override fun completeOnboarding() {}
}

// Заглушки компонентов шагов (подправьте под ваши реальные интерфейсы, если нужно)
private object PreviewWelcomeStepComponent : WelcomeStepComponent {
    override fun onNextClicked() {
        TODO("Not yet implemented")
    }

    override fun onSkipClicked() {
        TODO("Not yet implemented")
    }
}

private object PreviewFeaturesStepComponent : FeaturesStepComponent {
    override val features: Value<List<OnboardingFeature>> = MutableValue(listOf(OnboardingFeature("test", "description"), OnboardingFeature("test2", "description")))

    override fun onNextClicked() {
        TODO("Not yet implemented")
    }

    override fun onBackClicked() {
        TODO("Not yet implemented")
    }

    override fun onSkipClicked() {
        TODO("Not yet implemented")
    }
}

private object PreviewPermissionsStepComponent : PermissionsStepComponent {
    override val permissions: Value<List<PermissionItem>> = MutableValue(listOf(PermissionItem(title = "test", "description")))

    override fun onPermissionRequested(permission: PermissionItem) {
        TODO("Not yet implemented")
    }

    override fun onNextClicked() {
        TODO("Not yet implemented")
    }

    override fun onBackClicked() {
        TODO("Not yet implemented")
    }

    override fun onSkipClicked() {
        TODO("Not yet implemented")
    }
}

private object PreviewFinalStepComponent : FinalStepComponent {
    override fun onCompleteClicked() {
        TODO("Not yet implemented")
    }

    override fun onBackClicked() {
        TODO("Not yet implemented")
    }
}

// --- Превью разных состояний онбординга ---

@Preview
@Composable
private fun Onboarding_Welcome_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Welcome(PreviewWelcomeStepComponent),
                        current = 1,
                        total = 4
                    ),
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun Onboarding_Features_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Features(PreviewFeaturesStepComponent),
                        current = 2,
                        total = 4
                    ),
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun Onboarding_Permissions_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Permissions(PreviewPermissionsStepComponent),
                        current = 3,
                        total = 4
                    ),
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun Onboarding_Final_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Final(PreviewFinalStepComponent),
                        current = 4,
                        total = 4
                    ),
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}
