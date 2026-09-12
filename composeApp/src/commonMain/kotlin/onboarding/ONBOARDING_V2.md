# Onboarding System Documentation (V2)

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Components](#components)
4. [User Flow](#user-flow)
5. [API Reference](#api-reference)
6. [Analytics Events](#analytics-events)
7. [Integration Guide](#integration-guide)

## Overview

The Onboarding System is a 4-step user introduction flow built for the Cambridge Dictionary KMM application. It introduces new users to the app, lets them try searching for a word, handles permission requests, and motivates an immediate first action.

### Goals
- **Interactive Introduction**: Let users experience the core search feature during onboarding
- **Permission Management**: Request necessary permissions with clear user benefits
- **User Engagement**: Create motivation to start using the app immediately
- **Analytics Integration**: Track user behavior, search attempts, and conversion rates
- **Smooth Integration**: Seamlessly integrate with the existing Decompose-based architecture

### Key Features
- **4-Step Flow**: Welcome, Try Search, Permissions, Final
- **Live Search Experience**: Users perform a real dictionary search during onboarding
- **Centralized Navigation**: Navigation buttons (back/skip/next) managed by the parent component via `OnboardingNavigation`
- **Completed Steps Tracking**: Uses a `Set<String>` to prevent double-counting on back/forward navigation
- **Progress Indication**: Visual progress bar with step counter (e.g., "2/4")
- **Error Handling**: Classified search errors (network, timeout, server, not_found) with retry support
- **Slow Search Indicator**: Visual feedback when search takes longer than 3 seconds
- **Shared Animations**: Support for shared element transitions between steps
- **Abandonment Tracking**: Detects when user leaves onboarding without completing or skipping

## Architecture

The onboarding system follows the Decompose Component pattern used throughout the application, with a hierarchical structure that manages navigation between steps.

### Component Hierarchy

```
OnboardingComponent (Main coordinator)
├── WelcomeStepComponent (Step 1 — index 0)
├── TrySearchStepComponent (Step 2 — index 1)
├── PermissionsStepComponent (Step 3 — index 2)
└── FinalStepComponent (Step 4 — index 3)
```

### Core Design Patterns

1. **Component Pattern**: Each step is a separate component with its own business logic and UI
2. **Output-Based Communication**: Components communicate through typed Output events
3. **Centralized Navigation**: `OnboardingNavigation` with left/center/right buttons is managed by the parent `OnboardingComponent`, not individual steps
4. **State Management**: Uses Decompose's `Value` and `MutableValue` for reactive state
5. **Dependency Injection**: Components receive dependencies through Koin DI via `ComponentFactory`
6. **Error Isolation**: Each component handles its own errors via `ErrorHandler`

### Directory Structure

```
onboarding/
├── OnboardingComponent.kt          # Main coordinator component
├── OnboardingContent.kt            # Main UI composition
├── OnboardingModels.kt             # Data models (progress, navigation, permissions)
├── ONBOARDING.md                   # Legacy documentation
├── ONBOARDING_V2.md                # This file
└── steps/
    ├── WelcomeStepComponent.kt     # Welcome step business logic
    ├── WelcomeStepContent.kt       # Welcome step UI
    ├── TrySearchStepComponent.kt   # Try search step business logic
    ├── TrySearchStepContent.kt     # Try search step UI
    ├── PermissionsStepComponent.kt # Permissions step business logic
    ├── PermissionsStepContent.kt   # Permissions step UI
    ├── FinalStepComponent.kt       # Final step business logic
    └── FinalStepContent.kt         # Final step UI
```

## Components

### OnboardingComponent

The main coordinator component that manages the overall onboarding flow, navigation state, analytics, and step transitions.

#### Responsibilities
- **Navigation Management**: Controls movement between steps via a Decompose `ChildStack`
- **Navigation Buttons**: Builds `OnboardingNavigation` (left/center/right buttons) for each step configuration
- **Progress Tracking**: Computes `OnboardingProgress` from the active stack configuration
- **Completed Steps**: Maintains a `Set<String>` of completed step names to prevent double-counting
- **Analytics**: Tracks step views, completions, navigation clicks, skip, abandon, and try-search exit events
- **Settings Integration**: Persists onboarding completion via `SettingsRepository`
- **TrySearch Reactivity**: Subscribes to `TrySearchStepComponent.canContinue` to dynamically show/hide the "Next" button

#### Navigation Button Configuration per Step

| Step | Left (Back) | Center (Skip) | Right (Primary) |
|------|-------------|----------------|-----------------|
| Welcome | -- | Skip | Try it now |
| TrySearch | Back | Skip | Next (visible only when `canContinue = true`) |
| Permissions | Back | Skip | Next |
| Final | Back | -- | Find my first word |

### Step Components

#### WelcomeStepComponent
- **Purpose**: Present the app's value proposition and invite the user to try it
- **Actions**: `onNextClicked()`, `onSkipClicked()`
- **Outputs**: `NextClicked`, `SkipClicked`
- **Analytics**: Navigation tracked centrally via `onboarding_navigation_clicked`

#### TrySearchStepComponent
- **Purpose**: Let users perform a real dictionary search during onboarding
- **State**: `searchQuery`, `searchState`, `suggestedWords`, `canContinue`
- **Suggested Words**: Pre-populated list: "hello", "serendipity", "ubiquitous"
- **Search Methods**: `"typed"` (user submits manually) or `"suggestion_tap"` (user taps a suggestion)
- **Search States**:
  - `Idle` -- initial state, no search performed
  - `Loading` -- search in progress
  - `SlowSearch(query)` -- search taking longer than 3 seconds
  - `Success(wordDetails)` -- search returned results
  - `Error(errorType, query)` -- search failed
- **Error Types**: `NOT_FOUND`, `NETWORK`, `TIMEOUT`, `SERVER`, `CANCELLED`, `UNKNOWN`
- **Timeouts**: Search timeout at 20 seconds, slow search indicator at 3 seconds
- **Retry**: `retrySearch()` increments `retryCount` and re-executes with the last query
- **Entry/Attempt IDs**: Each component instance gets a unique `entryId`; each search attempt gets a unique `attemptId`
- **Actions**: `onSearchQueryChanged(query)`, `onSearchSubmit()`, `onSuggestionClicked(word)`, `onContinueClicked()`, `retrySearch()`
- **Outputs**: `SearchCompleted(word, method, suggestionPosition, timeOnStepMs, entryId)`
- **Analytics**: Tracks request start/finish, error shown, CTA enabled, and exit events with attempt-level granularity

#### PermissionsStepComponent
- **Purpose**: Request permissions with clear user benefits
- **State**: `permissions` (list of `PermissionItem`), `notificationPermissionRequested`
- **Permissions Handled**:
  - Notifications (optional, requires system dialog)
  - Internet (required, always granted)
- **Real Integration**: Uses `NotificationPermissionHandler` for actual permission requests; subscribes to `permissionState` changes and re-checks on lifecycle resume
- **Actions**: `onPermissionRequested(permission)`, `onOpenSettingsClicked(permission)`, `onNextClicked()`, `onBackClicked()`, `onSkipClicked()`
- **Outputs**: `NextClicked`, `BackClicked`, `SkipClicked`, `PermissionGranted(permissionType)`
- **Analytics**: Tracks permission requested, granted, denied, and settings opened events

#### FinalStepComponent
- **Purpose**: Motivate the user to start using the app immediately
- **Actions**: `onCompleteClicked()`, `onBackClicked()`
- **Outputs**: `CompleteClicked`, `BackClicked`
- **Analytics**: Navigation tracked centrally via `onboarding_navigation_clicked`
- **Note**: An `EmptyFinalStepComponent` stub exists for preview/test use

## User Flow

### Flow Diagram

```
App Launch
    |
SplashScreen
    |
Check Onboarding Status
    |
+-------------------+    +----------------+
| First Time User   |    | Returning User |
+--------+----------+    +-------+--------+
         |                        |
   Onboarding Flow           Home Screen
         |
   +-----------+
   |  Welcome  | <--+
   |  (Step 1) |    |
   +-----+-----+    |
         |          |
   +-----------+    |
   | TrySearch |    | Skip
   |  (Step 2) |    | Option
   +-----+-----+    |
         |          |
   +-----------+    |
   |Permissions|    |
   |  (Step 3) |    |
   +-----+-----+    |
         |          |
   +-----------+    |
   |   Final   |    |
   |  (Step 4) |    |
   +-----+-----+    |
         |          |
   +-----------+    |
   | Complete  |    |
   +-----+-----+    |
         |          |
   +-----------+    |
   |   Home    | <--+
   |  Screen   |
   +-----------+
```

### Step-by-Step User Journey

1. **App Launch**: User opens the app for the first time
2. **Splash Screen**: Checks onboarding completion status via `SettingsRepository`
3. **Welcome Step**: User sees the value proposition; options: "Try it now" or "Skip"
4. **Try Search Step**: User types a word or taps a suggestion; a real dictionary search is performed; on success the "Next" button appears; on error a retry option is shown
5. **Permissions Step**: User sees permission cards with benefits; can grant notifications or skip; options: Next, Back, Skip
6. **Final Step**: User sees motivation to find their first word; options: "Find my first word" or Back
7. **Completion**: Onboarding marked as completed in `SettingsRepository`; navigation to Home

### Permission Handling Flow

```
PermissionsStepComponent
    |
Display Permission List
    |
User Clicks "Grant Permission"
    |
NotificationPermissionHandler.requestPermission()
    |
System Permission Dialog
    |
+---------------+    +---------------+
|   Granted     |    |   Denied      |
+-------+-------+    +-------+-------+
        |                     |
  Update UI State       Update UI State
  Track "granted"       Track "denied"
  Emit PermissionGranted
        |                     |
  Continue Flow         Continue Flow
```

## API Reference

### OnboardingComponent Interface

```kotlin
interface OnboardingComponent : AnalyticsScreenProvider {
    val childStack: Value<ChildStack<*, Child>>
    val progress: Value<OnboardingProgress>
    val navigation: Value<OnboardingNavigation>

    fun nextStep()
    fun previousStep()
    fun skipOnboarding()
    fun completeOnboarding()

    sealed class Child {
        data class Welcome(val component: WelcomeStepComponent) : Child()
        data class TrySearch(val component: TrySearchStepComponent) : Child()
        data class Permissions(val component: PermissionsStepComponent) : Child()
        data class Final(val component: FinalStepComponent) : Child()
    }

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

#### TrySearchStepComponent
```kotlin
interface TrySearchStepComponent {
    val entryId: String
    val searchQuery: Value<String>
    val searchState: Value<SearchState>
    val suggestedWords: Value<List<String>>
    val canContinue: Value<Boolean>

    fun onSearchQueryChanged(query: String)
    fun onSearchSubmit()
    fun onSuggestionClicked(word: String)
    fun onContinueClicked()
    fun retrySearch()

    enum class SearchErrorType {
        NOT_FOUND, NETWORK, TIMEOUT, SERVER, CANCELLED, UNKNOWN
    }

    sealed class SearchState {
        data object Idle : SearchState()
        data object Loading : SearchState()
        data class SlowSearch(val query: String) : SearchState()
        data class Success(val wordDetails: WordDetails) : SearchState()
        data class Error(val errorType: SearchErrorType, val query: String) : SearchState()
    }

    sealed class Output {
        data class SearchCompleted(
            val word: String,
            val method: String,
            val suggestionPosition: Int? = null,
            val timeOnStepMs: Long = 0L,
            val entryId: String = ""
        ) : Output()
    }
}
```

#### PermissionsStepComponent
```kotlin
interface PermissionsStepComponent {
    val permissions: Value<List<PermissionItem>>
    val notificationPermissionRequested: Value<Boolean>

    fun onPermissionRequested(permission: PermissionItem)
    fun onOpenSettingsClicked(permission: PermissionItem)
    fun onNextClicked()
    fun onBackClicked()
    fun onSkipClicked()

    sealed class Output {
        data object NextClicked : Output()
        data object BackClicked : Output()
        data object SkipClicked : Output()
        data class PermissionGranted(val permissionType: String) : Output()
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
    val currentStep: Int,   // 1-based (1..4)
    val totalSteps: Int     // always 4
) {
    val progressPercentage: Float  // currentStep / totalSteps
}
```

#### OnboardingNavigation
```kotlin
data class OnboardingNavigation(
    val leftButton: NavigationButton? = null,
    val centerButton: NavigationButton? = null,
    val rightButton: NavigationButton? = null
)
```

#### NavigationButton
```kotlin
data class NavigationButton(
    val text: StringDesc,
    val isVisible: Boolean = true,
    val isEnabled: Boolean = true,
    val action: () -> Unit
)
```

#### PermissionItem
```kotlin
data class PermissionItem(
    val title: StringDesc,
    val description: StringDesc,
    val emoji: String,
    val permissionType: PermissionType,
    val isRequired: Boolean = false,
    val isGranted: Boolean = false,
    val permissionState: PermissionState = PermissionState.NotRequested
) {
    enum class PermissionType(val text: String) {
        Notifications("notification"), Internet("internet")
    }
}
```

#### OnboardingBackground
```kotlin
val OnboardingBackground = Color(0xFFF9F9F9)
```

## Analytics Events

All analytics functions are defined in `AnalyticsEvents.kt` as static methods on the `AnalyticsEvents` object. Each function wraps a try/catch and logs via Napier on failure.

### Onboarding Flow Events

| Function | Event Name | Parameters | Fired When |
|----------|-----------|------------|------------|
| `trackOnboardingStarted` | `onboarding_started` | -- | Component initialized |
| `trackOnboardingStepViewed` | `onboarding_step_viewed` | `step_name`, `step_index` | User navigates to a new step (deduped by index) |
| `trackOnboardingStepCompleted` | `onboarding_step_completed` | `step_name`, `step_index`, `completion_time` | User advances past a step via "Next" |
| `trackOnboardingNavigationClicked` | `onboarding_navigation_clicked` | `button_type`, `current_step`, `action` | Any navigation button pressed (next/back/skip/complete) |
| `trackOnboardingCompleted` | `onboarding_completed` | `total_time`, `steps_completed`, `permissions_granted` | User finishes the full flow |
| `trackOnboardingSkipped` | `onboarding_skipped` | `current_step`, `step_index`, `total_time` | User skips onboarding |
| `trackOnboardingAbandoned` | `onboarding_abandoned` | `current_step`, `step_index`, `total_time` | Component destroyed without complete or skip |

### Permission Events

| Function | Event Name | Parameters | Fired When |
|----------|-----------|------------|------------|
| `trackOnboardingPermissionRequested` | `onboarding_permission_requested` | `permission_type`, `is_required` | User taps "Grant" on a permission |
| `trackOnboardingPermissionGranted` | `onboarding_permission_granted` | `permission_type`, `is_required` | Permission state changes to granted |
| `trackOnboardingPermissionDenied` | `onboarding_permission_denied` | `permission_type`, `is_required` | Permission state changes to denied |
| `trackOnboardingPermissionSettingsOpened` | `onboarding_permission_settings_opened` | `permission_type` | User opens app settings for a permission |

### Try Search Events

| Function | Event Name | Parameters | Fired When |
|----------|-----------|------------|------------|
| `trackOnboardingTrySearchRequestStarted` | `onboarding_try_search_request_started` | `attempt_id`, `entry_id`, `query_length`, `method`, `retry_count` | Search request begins |
| `trackOnboardingTrySearchRequestFinished` | `onboarding_try_search_request_finished` | `attempt_id`, `entry_id`, `success`, `latency_ms`, `error_type`, `retry_count` | Search request ends (success or failure) |
| `trackOnboardingTrySearchErrorShown` | `onboarding_try_search_error_shown` | `attempt_id`, `entry_id`, `error_type` | Error UI displayed to user |
| `trackOnboardingTrySearchCtaEnabled` | `onboarding_try_search_cta_enabled` | `attempt_id`, `entry_id` | "Next" button becomes visible after successful search |
| `trackOnboardingTrySearchCompleted` | `onboarding_try_search_completed` | `word`, `method`, `suggestion_position`, `time_on_step_ms` | User proceeds after a successful search |
| `trackOnboardingTrySearchSkipped` | `onboarding_try_search_skipped` | `time_on_step_ms` | User skips from the try search step |
| `trackOnboardingTrySearchExit` | `onboarding_try_search_exit` | `entry_id`, `exit_reason`, `time_on_step_ms` | User leaves the try search step (reason: "next", "back", or "skip") |

Additionally, `trackWordSearched` (a general app event) is fired from `TrySearchStepComponent` with `searchSource = "onboarding_try_search"` on both successful and not-found results.

## Integration Guide

### Component Factory

The onboarding components are created through `ComponentFactory`, which provides factory methods for each step:

- `createOnboardingComponent(componentContext, onOutput)` -- creates the root coordinator
- `createWelcomeStepComponent(componentContext, onOutput)` -- creates the welcome step
- `createTrySearchStepComponent(componentContext, onOutput)` -- creates the try search step (requires `DictionaryRepository`, `AnalyticsTracker`, `ErrorHandler`)
- `createPermissionsStepComponent(componentContext, onOutput)` -- creates the permissions step (requires `AnalyticsTracker`, `ErrorHandler`, `NotificationPermissionHandler`)
- `createFinalStepComponent(componentContext, onOutput)` -- creates the final step

### Root Component Integration

Add onboarding as a navigation destination in the root component's `Config` sealed class and `createChild` factory. Handle `OnboardingComponent.Output.OnboardingCompleted` and `OnboardingComponent.Output.OnboardingSkipped` by navigating to the home screen.

### Splash Screen Integration

Check `settingsRepository.isOnboardingCompleted()` during splash. If false, navigate to onboarding; if true, navigate to home.

### Required Dependencies

- `SettingsRepository` -- persists onboarding completion state
- `AnalyticsTracker` -- tracks all onboarding analytics events
- `ErrorHandler` -- handles errors throughout the flow
- `NotificationPermissionHandler` -- manages system permission requests (platform-specific)
- `DictionaryRepository` -- performs dictionary lookups for the try search step
- `ComponentFactory` -- creates child step components
