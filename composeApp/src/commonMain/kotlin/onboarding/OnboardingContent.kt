@file:OptIn(ExperimentalSharedTransitionApi::class)

package onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QProgressBar
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import onboarding.steps.*
import org.jetbrains.compose.ui.tooling.preview.Preview
import localization.String
import localization.StringDesc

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
            .background(Quire.colors.bg)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            OnboardingProgressBar(
                progress = progress.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Quire.spacing.s4, vertical = Quire.spacing.s2)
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
                        modifier = Modifier.fillMaxSize().background(Quire.colors.bg),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )


                    is OnboardingComponent.Child.Permissions -> PermissionsStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize().background(Quire.colors.bg),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )

                    is OnboardingComponent.Child.TrySearch -> TrySearchStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize().background(Quire.colors.bg),
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )

                    is OnboardingComponent.Child.Final -> FinalStepContent(
                        component = instance.component,
                        modifier = Modifier.fillMaxSize().background(Quire.colors.bg),
                    )
                }
            }
        }

        OnboardingNavigationButtons(
            component = component,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Quire.colors.bg
                        ),
                        startY = 0f,
                        endY = 40f
                    )
                )
                .padding(start = Quire.spacing.s4, end = Quire.spacing.s4, bottom = Quire.spacing.s4, top = Quire.spacing.s6)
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
                style = Quire.typography.label,
                color = Quire.colors.inkMuted
            )
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        QProgressBar(
            progress = progress.progressPercentage,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun OnboardingNavigationButtons(
    component: OnboardingComponent,
    modifier: Modifier = Modifier
) {
    val navigation = component.navigation.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Quire.spacing.s2),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AnimatedVisibility(
            visible = navigation.value.rightButton != null,
            enter = fadeIn(Quire.motion.revealSpec) + expandVertically(Quire.motion.contentSizeSpec),
            exit = fadeOut(Quire.motion.revealSpec) + shrinkVertically(Quire.motion.contentSizeSpec)
        ) {
            navigation.value.rightButton?.let { button ->
                QButton(
                    onClick = button.action,
                    enabled = button.isEnabled,
                    variant = QButtonVariant.Primary,
                    modifier = Modifier
                        .padding(top = Quire.spacing.s2)
                        .padding(horizontal = Quire.spacing.s7)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = String(button.text),
                        style = Quire.typography.label
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Quire.spacing.s2, vertical = Quire.spacing.s1),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left button (Back) - or empty spacer to maintain layout
            if (navigation.value.leftButton != null) {
                QButton(
                    onClick = navigation.value.leftButton!!.action,
                    enabled = navigation.value.leftButton!!.isEnabled,
                    variant = QButtonVariant.Ghost,
                ) {
                    Text(
                        text = String(navigation.value.leftButton!!.text),
                        style = Quire.typography.label
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(Quire.dimensions.rule))
            }

            // Center/Right button (Skip) - or empty spacer
            if (navigation.value.centerButton != null) {
                QButton(
                    onClick = navigation.value.centerButton!!.action,
                    enabled = navigation.value.centerButton!!.isEnabled,
                    variant = QButtonVariant.Ghost,
                ) {
                    Text(
                        text = String(navigation.value.centerButton!!.text),
                        style = Quire.typography.label
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(Quire.dimensions.rule))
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

    override val navigation = MutableValue(
        OnboardingNavigation(
            leftButton = if (current > 1) NavigationButton(StringDesc.raw("Back")) {} else null,
            centerButton = if (current < total) NavigationButton(StringDesc.raw("Skip")) {} else null,
            rightButton = NavigationButton(
                StringDesc.raw(when (current) {
                    1 -> "Try it now"
                    total -> "Find my first word"
                    else -> "Next"
                })
            ) {}
        )
    )

    override fun previousStep() {}
    override fun nextStep() {}
    override fun skipOnboarding() {}
    override fun completeOnboarding() {}
    override fun getScreenName(): String = "onboarding_preview"
}

// Preview component stubs
private object PreviewWelcomeStepComponent : WelcomeStepComponent {
    override fun onNextClicked() {}
    override fun onSkipClicked() {}
}


private object PreviewPermissionsStepComponent : PermissionsStepComponent {
    override val permissions: Value<List<PermissionItem>> = MutableValue(
        listOf(
//            PermissionItem(
//                title = "🔔 Notifications",
//                description = "We'll remind you to review words",
//                isRequired = false,
//                isGranted = false
//            ),
//            PermissionItem(
//                title = "🌐 Internet",
//                description = "Access to the full Cambridge database",
//                isRequired = true,
//                isGranted = true
//            )
        )
    )
    override val notificationPermissionRequested: Value<Boolean> = MutableValue(false)

    override fun onPermissionRequested(permission: PermissionItem) {}
    override fun onOpenSettingsClicked(permission: PermissionItem) {}
    override fun onNextClicked() {}
    override fun onBackClicked() {}
    override fun onSkipClicked() {}
}

private object PreviewFinalStepComponent : FinalStepComponent {
    override fun onCompleteClicked() {}
    override fun onBackClicked() {}
}

// --- Preview different onboarding states ---

@Preview
@Composable
private fun Onboarding_Welcome_Preview() {
    QuireTheme(QuirePalette.Navy) {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Welcome(PreviewWelcomeStepComponent),
                        current = 1,
                        total = 3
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
    QuireTheme(QuirePalette.Navy) {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Permissions(PreviewPermissionsStepComponent),
                        current = 2,
                        total = 3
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
    QuireTheme(QuirePalette.Navy) {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OnboardingContent(
                    component = PreviewOnboardingComponent(
                        initialStep = OnboardingComponent.Child.Final(PreviewFinalStepComponent),
                        current = 3,
                        total = 3
                    ),
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}
