# Analytics System

This package provides a comprehensive analytics system for the Cambridge Dictionary mobile app, supporting multiple analytics platforms through a unified facade pattern.

## Architecture

### Core Components

1. **AnalyticsTracker Interface**: Core interface defining common analytics operations
2. **AnalyticsFacade**: Central facade routing events to multiple analytics providers
3. **AnalyticsEvents**: Event tracking methods with predefined events for the app
4. **DeviceIdProvider**: Platform-specific device identification with privacy compliance

### Platform Implementations

**Android:**
- **AmplitudeAnalyticsAndroid**: Amplitude SDK with privacy-compliant device ID strategy
- **FirebaseAnalyticsImpl**: Firebase Analytics integration

**iOS:**
- **AmplitudeAnalyticsIOS**: Placeholder implementation (logs to console)

### User Identification Strategy

The system uses a sophisticated user identification approach:

**Authenticated Users:**
- Uses Firebase User ID via `setUserId(user.id)`

**Anonymous Users:**
- Uses device ID with format: `"{deviceId}"`
- Managed by `DeviceIdProvider`

**Device ID Priority (Android):**
1. App Set ID (privacy-friendly, resets after 13 months)
2. Advertising ID (user-resettable, respects opt-out)
3. Firebase Installation ID (app-scoped)
4. Random UUID (fallback with 'R' prefix)

## Usage

### Basic Event Tracking

Use the predefined events in `AnalyticsEvents`:

```kotlin
// Get analytics tracker from Koin
val analytics: AnalyticsTracker = get()

// Track word search
AnalyticsEvents.trackWordSearched(analytics, "example", true)

// Track favorite addition
AnalyticsEvents.trackFavoriteAdded(analytics, "example")

// Track screen view
AnalyticsEvents.trackScreenView(analytics, "search")

// Track review prompt interactions
AnalyticsEvents.trackReviewPromptShown(analytics, launchCount = 3, triggerSource = "favorites")
AnalyticsEvents.trackReviewPromptRateClicked(analytics, triggerSource = "favorites")

// Track update banner interactions
AnalyticsEvents.trackUpdateBannerShown(analytics, currentVersion = "1.0", requiredVersion = "1.1")
AnalyticsEvents.trackUpdateBannerClicked(analytics, currentVersion = "1.0", requiredVersion = "1.1")

// Track settings interactions  
AnalyticsEvents.trackSettingsLanguageChanged(analytics, languageFrom = "English", languageTo = "Spanish")
AnalyticsEvents.trackSettingsManageAccountClicked(analytics, userAuthenticated = true)

// Track authentication flow
AnalyticsEvents.trackAuthScreenShown(analytics, authMode = "sign_in")
AnalyticsEvents.trackAuthEmailLoginAttempted(analytics, authMode = "sign_in")
AnalyticsEvents.trackAuthGoogleLoginSuccess(analytics)

// Track onboarding flow
analytics.logEvent("onboarding_started")
analytics.logEvent("onboarding_step_viewed", mapOf("step_name" to "welcome", "step_index" to 0))
analytics.logEvent("onboarding_permission_requested", mapOf("permission_type" to "notifications", "is_required" to false))
analytics.logEvent("onboarding_completed", mapOf("total_time" to 45000L, "steps_completed" to 3, "permissions_granted" to listOf("notifications")))

// Track try search instrumentation
AnalyticsEvents.trackOnboardingTrySearchRequestStarted(analytics, attemptId = "uuid", entryId = "uuid", queryLength = 5, method = "typed", retryCount = 0)
AnalyticsEvents.trackOnboardingTrySearchRequestFinished(analytics, attemptId = "uuid", entryId = "uuid", success = true, latencyMs = 450L, errorType = null, retryCount = 0)
AnalyticsEvents.trackOnboardingTrySearchErrorShown(analytics, attemptId = "uuid", entryId = "uuid", errorType = "network")
AnalyticsEvents.trackOnboardingTrySearchCtaEnabled(analytics, attemptId = "uuid", entryId = "uuid")
AnalyticsEvents.trackOnboardingTrySearchExit(analytics, entryId = "uuid", exitReason = "next", timeOnStepMs = 12000L)
```

### User Properties

```kotlin
// Set user properties
AnalyticsEvents.setHasFavorites(analytics, true)
AnalyticsEvents.setWordsSearchedCount(analytics, 10)

// Record the shipped Home/Search UI (called in RootComponent.init)
AnalyticsEvents.setHomeUiVariant(analytics, AnalyticsEvents.HOME_UI_VARIANT_V2)
```

For the Android 1.4.1 release, `home_ui_variant` is always `"v2"`: Home/Search V2 ships to all users and is not assigned by Remote Config. `"v1"` remains a historical value for comparisons with older versions, not a current control group. See [SPECS.md](./SPECS.md#home-suggestions-events) for suggestion event conditions.

### Predefined Events

All events follow `snake_case` naming:

**Core App Events:**
- `word_searched` - When user searches for a word
- `word_opened_from_list` - When user opens word from favorites/history
- `favorite_added` / `favorite_removed` - Favorite management
- `pronunciation_played` - Audio pronunciation played
- `random_word_viewed` - Word of the day viewed
- `app_open` - App launch
- `screen_view` - Screen navigation

**Review Banner Events:**
- `review_prompt_shown` - When review prompt is displayed to user
- `review_prompt_rate_clicked` - User clicked "Rate App" button
- `review_prompt_not_now_clicked` - User clicked "Not Now" button
- `review_prompt_dismissed` - User dismissed prompt (back/outside tap)

**Update Banner Events:**
- `update_banner_shown` - When forced update banner is displayed
- `update_banner_clicked` - User clicked update button
- `update_check_performed` - Version check executed on app start

**Settings/Profile Events:**
- `settings_language_changed` - User changed app language
- `settings_notifications_clicked` - User accessed notifications settings
- `settings_manage_account_clicked` - User clicked manage account
- `settings_privacy_policy_clicked` - User opened privacy policy
- `settings_help_center_clicked` - User accessed help center
- `settings_sign_in_clicked` - User clicked sign in from settings
- `settings_sign_out_clicked` - User clicked sign out

**Authentication Flow Events:**
- `auth_screen_shown` - Authentication screen displayed
- `auth_mode_switched` - User switched between sign in/up modes
- `auth_email_login_attempted` - Email/password login attempt
- `auth_email_login_success` - Email/password login succeeded
- `auth_email_login_failed` - Email/password login failed
- `auth_google_login_attempted` - Google login attempt
- `auth_google_login_success` - Google login succeeded
- `auth_google_login_failed` - Google login failed (error_type: null_data, configuration_error, unsupported_device, interrupted)
- `auth_form_validation_error` - Form validation error occurred
- `auth_screen_closed` - User closed authentication screen

**Google Auth Fallback Events:**
- `google_auth_fallback_shown` - Fallback sheet displayed when Google auth fails (error_type: no_account, credentials_not_found)
- `google_auth_settings_opened` - User opened device settings from fallback sheet
- `google_auth_switched_to_email` - User switched to email auth from fallback sheet

**Onboarding Flow Events:**
- `onboarding_started` - User enters onboarding flow
- `onboarding_step_viewed` - Specific onboarding step is displayed
- `onboarding_step_completed` - User successfully completes a step
- `onboarding_navigation_clicked` - User clicks navigation buttons (back/next/skip/complete)
- `onboarding_permission_requested` - User requests a permission
- `onboarding_permission_granted` - Permission is granted by system
- `onboarding_permission_denied` - Permission is denied by user
- `onboarding_completed` - User completes entire onboarding flow
- `onboarding_skipped` - User skips onboarding at any step
- `onboarding_abandoned` - User exits onboarding without completing
- `onboarding_try_search_request_started` - Search attempt initiated on Try Search step
- `onboarding_try_search_request_finished` - Search request completed (success or failure)
- `onboarding_try_search_error_shown` - Error message displayed to user during Try Search
- `onboarding_try_search_cta_enabled` - Next button enabled after successful search
- `onboarding_try_search_exit` - User leaves Try Search step (next/skip/back)

## Configuration

### Koin Module Setup

```kotlin
// Common module
val analyticsModule = module {
    single { AnalyticsFacade() }.binds(arrayOf(AnalyticsFacade::class, AnalyticsTracker::class))
}

// Android module  
val analyticsModuleAndroid = module {
    factory(named("amplitude")) { AmplitudeAnalyticsAndroid(androidContext()) }
    factory(named("firebase")) { FirebaseAnalyticsImpl(androidContext()) }
}
```

### Initialization

Analytics are automatically initialized through `AuthRepository` which:
- Sets user ID for authenticated users
- Sets device ID for logged-out users
- Manages user state transitions

### Privacy Compliance

The system follows Android privacy guidelines:
- Uses user-resettable identifiers
- Respects advertising opt-out preferences
- Falls back to Firebase Installation ID for non-ads use cases
- Implements proper device ID hierarchy per Google recommendations

## Error Handling

- All tracking methods include try-catch blocks
- Failures in one analytics provider don't affect others
- Debug logging via Napier for troubleshooting
- Graceful degradation when services are unavailable
