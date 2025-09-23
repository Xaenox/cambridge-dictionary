package onboarding

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import onboarding.steps.FinalStepContent
import onboarding.steps.FeaturesStepContent
import onboarding.steps.PermissionsStepContent
import onboarding.steps.WelcomeStepContent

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
                Text("Далее")
            }
        } else {
            Button(
                onClick = component::completeOnboarding
            ) {
                Text("Готово")
            }
        }
    }
}