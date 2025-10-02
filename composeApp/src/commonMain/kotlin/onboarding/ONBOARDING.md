# Onboarding System Documentation

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Components](#components)
4. [User Flow](#user-flow)
5. [API Reference](#api-reference)
6. [Integration Guide](#integration-guide)
7. [Troubleshooting](#troubleshooting)

## Overview

The Onboarding System is a comprehensive multi-step user introduction flow built for the Cambridge Dictionary KMM application. It provides new users with an interactive introduction to the app's key features, handles permission requests, and ensures a smooth first-time user experience.

### Goals
- **Problem-Solution Presentation**: Clearly communicate user pain points and our solution
- **Value-Focused Marketing**: Emphasize Cambridge University authority and personal benefits
- **Permission Management**: Request necessary permissions with clear user benefits
- **User Engagement**: Create motivation to start using the app immediately
- **Analytics Integration**: Track user behavior and conversion rates
- **Smooth Integration**: Seamlessly integrate with existing app architecture

### Key Features
- **Streamlined 3-Step Flow**: (Problem-Solution-Benefits, Permissions, Personalization)
- **Integrated Value Proposition**: Combines problem, solution, and key benefits on one screen
- **Authority Positioning**: Emphasizes Cambridge University credibility
- **Value-Driven Messaging**: Focus on personal benefits and results
- **Real Permission Integration**: Handles actual system permissions via `NotificationPermissionHandler`
- **Analytics Tracking**: Comprehensive event tracking throughout the flow
- **Skip Functionality**: Users can skip the onboarding at any point
- **Progress Indication**: Visual progress bar showing current step
- **Error Handling**: Robust error handling with graceful fallbacks
- **Shared Animations**: Support for shared element transitions

## Architecture

The onboarding system follows the Decompose Component pattern used throughout the application, with a hierarchical structure that manages navigation between different steps.

### Component Hierarchy

```
OnboardingComponent (Main coordinator)
├── WelcomeStepComponent (Step 1)
├── FeaturesStepComponent (Step 2)
├── PermissionsStepComponent (Step 3)
└── FinalStepComponent (Step 4)
```

### Core Design Patterns

1. **Component Pattern**: Each step is a separate component with its own business logic and UI
2. **Output-Based Communication**: Components communicate through typed Output events
3. **State Management**: Uses Decompose's Value for reactive state management
4. **Dependency Injection**: Components receive dependencies through Koin DI
5. **Error Isolation**: Each component handles its own errors gracefully

### Directory Structure

```
onboarding/
├── OnboardingComponent.kt          # Main coordinator component
├── OnboardingContent.kt            # Main UI composition
├── OnboardingModels.kt             # Data models and types
└── steps/
    ├── WelcomeStepComponent.kt     # Welcome step business logic
    ├── WelcomeStepContent.kt       # Welcome step UI
    ├── FeaturesStepComponent.kt    # Features step business logic
    ├── FeaturesStepContent.kt      # Features step UI
    ├── PermissionsStepComponent.kt # Permissions step business logic
    ├── PermissionsStepContent.kt   # Permissions step UI
    ├── FinalStepComponent.kt       # Final step business logic
    └── FinalStepContent.kt         # Final step UI
```

## Components

### OnboardingComponent

The main coordinator component that manages the overall onboarding flow.

#### Responsibilities
- **Navigation Management**: Controls movement between steps
- **Progress Tracking**: Maintains current step progress
- **Step Validation**: Validates transitions between steps
- **Analytics**: Tracks step changes and completion events
- **Settings Integration**: Saves onboarding completion state

#### Key Properties
```kotlin
interface OnboardingComponent {
    val childStack: Value<ChildStack<*, Child>>
    val progress: Value<OnboardingProgress>

    fun nextStep()
    fun previousStep()
    fun skipOnboarding()
    fun completeOnboarding()
}
```

#### Navigation Flow
```
Welcome → Features → Permissions → Final → Complete
    ↓         ↓          ↓         ↓
   Skip      Skip       Skip     ←─┘
    ↓         ↓          ↓
    └─────────┴──────────┴──────→ Home
```

### Step Components

Each step follows a consistent pattern with component and content separation.

#### WelcomeStepComponent
- **Purpose**: Present problem, solution, and key value propositions in one integrated view
- **Messaging Structure**:
  - **Problem**: "Забываете английские слова через день?"
  - **Solution**: "Cambridge Dictionary поможет запомнить навсегда"
  - **Value Propositions**:
    - 🎯 **Официальные определения** - Проверенные Cambridge University
    - 🔊 **Правильное произношение** - Настоящий британский или американский акцент
    - ❤️ **Персональная коллекция** - Ваши слова всегда под рукой
- **Marketing Focus**: Complete value story on one screen
- **Actions**: "Попробовать прямо сейчас", Skip
- **Analytics**: Tracks integrated value proposition engagement

#### PermissionsStepComponent
- **Purpose**: Request permissions with clear user benefits
- **Title**: "Настройте для лучшего результата"
- **Messaging**: "Эти разрешения помогут вам не забывать учиться"
- **Real Integration**: Uses `NotificationPermissionHandler` for actual permission requests
- **Permissions Handled**:
  - 🔔 **Уведомления**: "Напомним повторить слова" (Optional)
  - 🌐 **Интернет**: "Доступ к полной базе Cambridge" (Required, always granted)
- **State Management**: Reactive permission state updates
- **Actions**: Next, Back, Skip, Request Permission

#### FinalStepComponent
- **Purpose**: Emphasize personalization and motivate first action
- **Title**: "Создайте свой персональный словарь"
- **Messaging**:
  - "История поиска и избранное - ваша личная библиотека слов"
  - "Ваши слова синхронизируются между устройствами"
  - "Готовы начать? Начните с поиска любого слова"
- **Focus**: Personal ownership and immediate action
- **Actions**: "Найти первое слово", Back
- **Completion**: Triggers onboarding completion and directs to search

## User Flow

### Flow Diagram

```
App Launch
    ↓
SplashScreen
    ↓
Check Onboarding Status
    ↓
┌─────────────────┐    ┌──────────────┐
│ First Time User │    │ Returning    │
│                 │    │ User         │
└─────────┬───────┘    └──────┬───────┘
          ↓                   ↓
    Onboarding Flow          Home Screen
          ↓
    ┌──────────┐
    │ Welcome  │ ←─┐
    │   Step   │   │
    └─────┬────┘   │
          ↓        │
    ┌──────────┐   │
    │ Features │   │ Skip
    │   Step   │   │ Option
    └─────┬────┘   │
          ↓        │
    ┌──────────┐   │
    │Permissions│   │
    │   Step   │   │
    └─────┬────┘   │
          ↓        │
    ┌──────────┐   │
    │  Final   │   │
    │   Step   │   │
    └─────┬────┘   │
          ↓        │
    ┌──────────┐   │
    │ Complete │   │
    └─────┬────┘   │
          ↓        │
    ┌──────────┐   │
    │   Home   │ ←─┘
    │  Screen  │
    └──────────┘
```

### Step-by-Step User Journey

1. **App Launch**: User opens app for the first time
2. **Splash Screen**: Checks onboarding completion status
3. **Integrated Problem-Solution-Benefits Step**:
   - User sees relatable problem: "Забываете английские слова через день?"
   - Immediate solution: "Cambridge Dictionary поможет запомнить навсегда"
   - Key value propositions displayed with visual hierarchy
   - Cambridge University credibility and personal benefits emphasized
   - Options: "Попробовать прямо сейчас", Skip
4. **Permissions Step**:
   - User sees permissions with clear personal benefits
   - "Настройте для лучшего результата"
   - Focus on how permissions help user achieve their goals
   - Options: Next, Back, Skip, Grant Permissions
5. **Personalization Step**:
   - User sees personal ownership concept
   - "Создайте свой персональный словарь"
   - Motivation for immediate action
   - Options: "Найти первое слово", Back
6. **Completion**:
   - Onboarding marked as completed in settings
   - Navigation to search functionality (immediate action)

### Permission Handling Flow

```
PermissionsStepComponent
    ↓
Display Permission List
    ↓
User Clicks "Grant Permission"
    ↓
NotificationPermissionHandler.requestPermission()
    ↓
System Permission Dialog
    ↓
┌──────────────┐    ┌──────────────┐
│   Granted    │    │   Denied     │
└──────┬───────┘    └──────┬───────┘
       ↓                   ↓
Update UI State      Update UI State
(Show "Granted")    (Keep "Grant" button)
       ↓                   ↓
Continue Flow       Continue Flow
```

## API Reference

### OnboardingComponent Interface

```kotlin
interface OnboardingComponent {
    // State
    val childStack: Value<ChildStack<*, Child>>
    val progress: Value<OnboardingProgress>

    // Actions
    fun nextStep()
    fun previousStep()
    fun skipOnboarding()
    fun completeOnboarding()

    // Child Components
    sealed class Child {
        data class Welcome(val component: WelcomeStepComponent) : Child()
        data class Features(val component: FeaturesStepComponent) : Child()
        data class Permissions(val component: PermissionsStepComponent) : Child()
        data class Final(val component: FinalStepComponent) : Child()
    }

    // Output Events
    sealed class Output {
        data object OnboardingCompleted : Output()
        data object OnboardingSkipped : Output()
    }
}
```

### Step Component Interfaces

#### WelcomeStepComponent
```kotlin
interface WelcomeStepComponent {
    fun onNextClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object SkipClicked : Output()
    }
}
```

#### FeaturesStepComponent
```kotlin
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
```

#### PermissionsStepComponent
```kotlin
interface PermissionsStepComponent {
    val permissions: Value<List<PermissionItem>>

    fun onPermissionRequested(permission: PermissionItem)
    fun onNextClicked()
    fun onBackClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object BackClicked : Output()
        data object SkipClicked : Output()
    }
}
```

#### FinalStepComponent
```kotlin
interface FinalStepComponent {
    fun onCompleteClicked()
    fun onBackClicked()

    sealed class Output {
        data object CompleteClicked : Output()
        data object BackClicked : Output()
    }
}
```

### Data Models

#### OnboardingProgress
```kotlin
data class OnboardingProgress(
    val currentStep: Int,
    val totalSteps: Int
) {
    val progressPercentage: Float =
        if (totalSteps > 0) currentStep.toFloat() / totalSteps else 0f
}
```

#### OnboardingFeature
```kotlin
data class OnboardingFeature(
    val title: String,
    val description: String,
    val iconResName: String? = null
)
```

#### PermissionItem
```kotlin
data class PermissionItem(
    val title: String,
    val description: String,
    val isRequired: Boolean = false,
    val isGranted: Boolean = false
)
```

#### OnboardingStep
```kotlin
@Serializable
sealed class OnboardingStep {
    @Serializable
    data object Welcome : OnboardingStep()

    @Serializable
    data object Features : OnboardingStep()

    @Serializable
    data object Permissions : OnboardingStep()

    @Serializable
    data object Final : OnboardingStep()
}
```

### Analytics Events

The system tracks various analytics events throughout the user journey:

#### Onboarding Flow Events
- `onboarding_step_changed`: When user moves to a new step
- `onboarding_completed`: When user completes the full flow
- `onboarding_skipped`: When user skips the onboarding

#### Step-Specific Events
- `onboarding_welcome_next_clicked`
- `onboarding_welcome_skip_clicked`
- `onboarding_features_next_clicked`
- `onboarding_features_back_clicked`
- `onboarding_features_skip_clicked`
- `onboarding_permissions_next_clicked`
- `onboarding_permissions_back_clicked`
- `onboarding_permissions_skip_clicked`
- `onboarding_permission_requested`
- `onboarding_final_complete_clicked`
- `onboarding_final_back_clicked`

#### Event Properties
Events include relevant context:
```kotlin
// Step changed event
mapOf(
    "step" to "welcome|features|permissions|final",
    "step_index" to 0..3
)

// Skip event
mapOf(
    "current_step" to stepName,
    "progress_percentage" to 0.0..1.0
)

// Permission requested event
mapOf(
    "permission_title" to permissionTitle,
    "is_required" to true|false
)

// Permissions next clicked
mapOf(
    "granted_permissions" to listOf("Notifications", "Internet")
)
```

## Integration Guide

### Adding the Onboarding System to Your App

#### 1. Component Factory Integration

The system integrates through the `ComponentFactory`:

```kotlin
// In ComponentFactory.kt
fun createOnboardingComponent(
    componentContext: ComponentContext,
    onOutput: OnOutput<OnboardingComponent.Output>
): OnboardingComponent = DefaultOnboardingComponent(
    componentContext = componentContext,
    componentFactory = this,
    analytics = get(),
    settingsRepository = get(),
    errorHandler = get(),
    onOutput = onOutput
)
```

#### 2. Root Component Integration

Add onboarding to the navigation stack:

```kotlin
// In RootComponent.kt
@Serializable
private sealed class Config {
    // ... other configs
    @Serializable
    data object Onboarding : Config()
}

private fun createChild(config: Config, componentContext: ComponentContext) = when (config) {
    // ... other cases
    Config.Onboarding -> RootComponent.Child.Onboarding(
        componentFactory.createOnboardingComponent(
            componentContext = componentContext,
            onOutput = ::onOnboardingOutput
        )
    )
}

private fun onOnboardingOutput(output: OnboardingComponent.Output) {
    when (output) {
        OnboardingComponent.Output.OnboardingCompleted,
        OnboardingComponent.Output.OnboardingSkipped -> {
            navigation.replaceAll(Config.Home)
        }
    }
}
```

#### 3. Splash Screen Integration

Check onboarding status in the splash screen:

```kotlin
// In SplashScreenComponent.kt
private suspend fun checkOnboardingStatus() {
    val isOnboardingCompleted = settingsRepository.isOnboardingCompleted()
    state.value = SplashScreenComponent.State.Completed

    if (isOnboardingCompleted) {
        onOutput(SplashScreenComponent.Output.NavigateToHome)
    } else {
        onOutput(SplashScreenComponent.Output.NavigateToOnboarding)
    }
}
```

#### 4. Settings Repository Integration

Ensure your settings repository supports onboarding state:

```kotlin
// In SettingsRepository.kt
interface SettingsRepository {
    suspend fun isOnboardingCompleted(): Boolean
    suspend fun setOnboardingCompleted(completed: Boolean)
}
```

#### 5. Permission Handler Integration

The system requires a `NotificationPermissionHandler` implementation:

```kotlin
// Platform-specific implementation required
interface NotificationPermissionHandler {
    val permissionState: Value<PermissionState>
    fun areNotificationsPermissionGranted(): Boolean
    suspend fun requestPermission()
    suspend fun checkNotificationPermission()
}
```

### Adding New Onboarding Steps

To add a new step to the onboarding flow:

#### 1. Create Step Component

```kotlin
// NewStepComponent.kt
interface NewStepComponent {
    // Define state and actions
    fun onNextClicked()
    fun onBackClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object BackClicked : Output()
    }
}

class DefaultNewStepComponent(
    componentContext: ComponentContext,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler,
    private val onOutput: OnOutput<NewStepComponent.Output>
) : NewStepComponent, ComponentContext by componentContext {

    override fun onNextClicked() {
        try {
            analytics.logEvent("onboarding_new_step_next_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "NewStepComponent", showError = false)
            }
        }
        onOutput(NewStepComponent.Output.NextClicked)
    }

    override fun onBackClicked() {
        try {
            analytics.logEvent("onboarding_new_step_back_clicked")
        } catch (e: Exception) {
            componentScope.launch {
                errorHandler.handle(e, "NewStepComponent", showError = false)
            }
        }
        onOutput(NewStepComponent.Output.BackClicked)
    }
}
```

#### 2. Create Step Content

```kotlin
// NewStepContent.kt
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NewStepContent(
    component: NewStepComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Your step content here

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = component::onBackClicked) {
                Text("Назад")
            }

            Button(onClick = component::onNextClicked) {
                Text("Далее")
            }
        }
    }
}
```

#### 3. Update OnboardingComponent

```kotlin
// Add to OnboardingComponent.Child
sealed class Child {
    // ... existing children
    data class NewStep(val component: NewStepComponent) : Child()
}

// Add to Config
@Serializable
private sealed class Config {
    // ... existing configs
    @Serializable
    data object NewStep : Config()
}

// Update navigation flow
override fun nextStep() {
    val currentConfig = childStack.value.active.configuration
    val nextConfig = when (currentConfig) {
        // ... existing cases
        Config.Permissions -> Config.NewStep  // Insert new step
        Config.NewStep -> Config.Final
        // ... rest of cases
    }
    // ... rest of logic
}

// Update progress calculation
override val progress: Value<OnboardingProgress> = childStack.map { stack ->
    val currentStepIndex = when (stack.active.configuration) {
        Config.Welcome -> 0
        Config.Features -> 1
        Config.Permissions -> 2
        Config.NewStep -> 3    // Add new step
        Config.Final -> 4      // Update final step index
        else -> 0
    }
    OnboardingProgress(currentStepIndex + 1, 5)  // Update total steps
}

// Add to createChild
private fun createChild(config: Config, componentContext: ComponentContext) = when (config) {
    // ... existing cases
    Config.NewStep -> OnboardingComponent.Child.NewStep(
        componentFactory.createNewStepComponent(
            componentContext = componentContext,
            onOutput = ::onNewStepOutput
        )
    )
}

// Add output handler
private fun onNewStepOutput(output: NewStepComponent.Output) {
    when (output) {
        NewStepComponent.Output.NextClicked -> nextStep()
        NewStepComponent.Output.BackClicked -> previousStep()
    }
}
```

#### 4. Update ComponentFactory

```kotlin
// In ComponentFactory.kt
fun createNewStepComponent(
    componentContext: ComponentContext,
    onOutput: OnOutput<NewStepComponent.Output>
): NewStepComponent = DefaultNewStepComponent(
    componentContext = componentContext,
    analytics = get(),
    errorHandler = get(),
    onOutput = onOutput
)
```

#### 5. Update OnboardingContent

```kotlin
// In OnboardingContent.kt
Children(
    stack = component.childStack,
    // ... existing parameters
) { child ->
    when (val instance = child.instance) {
        // ... existing cases
        is OnboardingComponent.Child.NewStep -> NewStepContent(
            component = instance.component,
            modifier = Modifier.fillMaxSize(),
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}
```

### Customizing Value Propositions

To modify the value propositions shown in the Features step:

```kotlin
// In FeaturesStepComponent.kt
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
```

**Key Principles for Value Propositions:**
- **Authority**: Mention Cambridge University credibility
- **Personal Benefit**: Focus on "your words", "your progress"
- **Emotional Connection**: Use emojis and relatable language
- **Specificity**: "британский или американский акцент" vs "good pronunciation"

### Customizing Permissions

To modify permissions requested in the Permissions step:

```kotlin
// In PermissionsStepComponent.kt
private val _permissions = MutableValue(
    listOf(
        PermissionItem(
            title = "🔔 Уведомления",
            description = "Напомним повторить слова",
            isRequired = false,
            isGranted = false
        ),
        PermissionItem(
            title = "🌐 Интернет",
            description = "Доступ к полной базе Cambridge",
            isRequired = true,
            isGranted = true
        )
    )
)

// Permission handling logic focuses on user benefits
override fun onPermissionRequested(permission: PermissionItem) {
    when (permission.title) {
        "🔔 Уведомления" -> {
            // Emphasize learning benefits, not technical features
            componentScope.safeLaunch(errorHandler = errorHandler) {
                permissionHandler.requestPermission()
            }
        }
        // ... other permissions
    }
}
```

**Key Principles for Permission Messaging:**
- **User Benefit Focus**: "Напомним повторить слова" vs "Send notifications"
- **Learning-Oriented**: Connect permissions to learning goals
- **Emoji Usage**: Visual recognition and friendliness
- **Concise**: Short, clear benefits

## Troubleshooting

### Common Issues

#### 1. Onboarding Shows Every Time App Starts

**Symptoms**: Onboarding appears on every app launch
**Cause**: Settings repository not saving completion state
**Solution**:
- Verify `SettingsRepository.setOnboardingCompleted()` is called
- Check settings persistence implementation
- Ensure proper Koin dependency injection

```kotlin
// Debug logging in SplashScreenComponent
private suspend fun checkOnboardingStatus() {
    val isOnboardingCompleted = settingsRepository.isOnboardingCompleted()
    Logger.d("Onboarding completed: $isOnboardingCompleted")  // Add this
    // ... rest of method
}
```

#### 2. Permission State Not Updating

**Symptoms**: Permission buttons don't reflect actual permission state
**Cause**: `NotificationPermissionHandler` not properly implemented
**Solution**:
- Verify platform-specific implementation exists
- Check permission state flow updates
- Ensure proper subscription in component

```kotlin
// In PermissionsStepComponent init
init {
    componentScope.launch {
        permissionHandler.permissionState.collect { state ->
            Logger.d("Permission state changed: $state")  // Add debugging
            updateNotificationPermissionState(state)
        }
    }
}
```

#### 3. Navigation Stuck on Specific Step

**Symptoms**: User can't proceed from certain step
**Cause**: Step validation or navigation logic issue
**Solution**:
- Check `validateStepTransition()` implementation
- Verify step output handling
- Debug navigation state

```kotlin
// In OnboardingComponent
override fun nextStep() {
    val currentConfig = childStack.value.active.configuration
    Logger.d("Current step: $currentConfig")  // Add debugging
    // ... rest of method
}
```

#### 4. Analytics Events Not Firing

**Symptoms**: No analytics data for onboarding
**Cause**: Analytics integration or error handling issues
**Solution**:
- Verify `AnalyticsTracker` implementation
- Check error handler configuration
- Ensure proper Koin injection

```kotlin
// Debug analytics in components
override fun onNextClicked() {
    try {
        Logger.d("Logging analytics event: onboarding_welcome_next_clicked")
        analytics.logEvent("onboarding_welcome_next_clicked")
    } catch (e: Exception) {
        Logger.e("Analytics error", e)  // Add error logging
        // ... error handling
    }
}
```

#### 5. Memory Leaks in Onboarding

**Symptoms**: App memory usage increases after onboarding
**Cause**: Component lifecycle not properly managed
**Solution**:
- Verify component disposal
- Check coroutine scope cleanup
- Ensure proper Decompose integration

```kotlin
// In component implementations
class DefaultWelcomeStepComponent(
    componentContext: ComponentContext,
    // ... other parameters
) : WelcomeStepComponent, ComponentContext by componentContext {

    // Ensure componentScope is used (from componentContext)
    // Don't create separate CoroutineScope instances
}
```

### Debug Tools

#### Enable Debug Logging

Add logging throughout the onboarding flow:

```kotlin
// In OnboardingComponent
private fun trackStepChanged(config: Config) {
    Logger.d("Onboarding step changed to: ${getStepName(config)}")
    // ... existing analytics logic
}
```

#### Check Component State

Use Decompose's state debugging:

```kotlin
// In any component
init {
    if (BuildConfig.DEBUG) {
        childStack.subscribe { stack ->
            Logger.d("Stack state: ${stack.active.configuration}")
        }
    }
}
```

#### Verify Dependencies

Check Koin dependency graph:

```kotlin
// In component creation
fun createOnboardingComponent(...): OnboardingComponent {
    Logger.d("Creating OnboardingComponent with dependencies:")
    Logger.d("Analytics: ${get<AnalyticsTracker>()}")
    Logger.d("Settings: ${get<SettingsRepository>()}")
    Logger.d("ErrorHandler: ${get<ErrorHandler>()}")

    return DefaultOnboardingComponent(...)
}
```

### Performance Considerations

#### 1. Component Creation Optimization

Components are created lazily when navigated to, but consider:
- Heavy initialization should be done in background coroutines
- Large data sets should be loaded asynchronously
- UI state should be computed reactively

#### 2. Memory Management

- Components are automatically disposed when popped from stack
- Coroutines use component scope for automatic cleanup
- Avoid holding references to component instances outside their lifecycle

#### 3. Animation Performance

- Shared transitions are optional and can be disabled for performance
- Stack animations can be customized or disabled
- Consider reducing animation complexity on lower-end devices

### Testing Strategies

#### Unit Testing Components

```kotlin
@Test
fun `onboarding component navigates correctly`() {
    // Setup component with test dependencies
    val component = DefaultOnboardingComponent(
        componentContext = testComponentContext,
        componentFactory = mockComponentFactory,
        analytics = mockAnalytics,
        settingsRepository = mockSettingsRepository,
        errorHandler = mockErrorHandler,
        onOutput = mockOutput
    )

    // Test navigation
    component.nextStep()

    // Verify state
    assertEquals(Config.Features, component.childStack.value.active.configuration)
}
```

#### Integration Testing

```kotlin
@Test
fun `complete onboarding flow saves state`() = runTest {
    // Setup real components with test repositories
    val settingsRepository = TestSettingsRepository()
    val component = createOnboardingComponent(settingsRepository)

    // Navigate through all steps
    repeat(4) { component.nextStep() }

    // Verify completion
    assertTrue(settingsRepository.isOnboardingCompleted())
}
```

#### UI Testing

```kotlin
@Test
fun `permission step requests real permissions`() {
    // Setup component with mock permission handler
    val permissionHandler = MockNotificationPermissionHandler()
    val component = createPermissionsStepComponent(permissionHandler)

    // Trigger permission request
    val notificationPermission = component.permissions.value.first { it.title == "Уведомления" }
    component.onPermissionRequested(notificationPermission)

    // Verify permission handler called
    verify(permissionHandler).requestPermission()
}
```

This comprehensive documentation provides everything needed to understand, integrate, extend, and troubleshoot the onboarding system. The system is designed to be maintainable, extensible, and robust while providing an excellent user experience for first-time app users.