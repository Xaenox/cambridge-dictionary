# Analytics Specification for Cambridge Dictionary Mobile App

## Purpose

Comprehensive analytics implementation for the Cambridge Dictionary mobile application (Android & iOS) using **AnalyticsFacade** with multiple analytics providers. The system collects user behavior data while maintaining privacy compliance and supporting cross-platform functionality.

## Requirements

### 1. Events to Track

#### Core App Events

| Event Name              | Parameters                                                  | When to Trigger                             |
|-------------------------|-------------------------------------------------------------|---------------------------------------------|
| `word_searched`         | `word: String`, `result_found: Boolean`, `search_source: String`, `is_first_search: Boolean` | When a user performs a word search |
| `word_opened_from_list` | `word: String`, `source: String` | When a user opens a word from a saved list  |
| `favorite_added`        | `word: String`                                              | When a user adds a word to favorites        |
| `favorite_removed`      | `word: String`                                              | When a user removes a word from favorites   |
| `pronunciation_played`  | `word: String`                                              | When a user taps the pronunciation button   |
| `random_word_viewed`    | `word: String`                                              | When the "word of the day" is viewed        |
| `app_open`              | —                                                           | Automatically tracked when the app launches |
| `screen_view`           | `screen_name: String`                                       | When a user opens any major screen          |

**Screen View Parameters:**
- `screen_name`: Screen identifier, one of:
  - `"home"` - Main home screen
  - `"search"` - Search screen
  - `"word_details"` - Word details/definition screen
  - `"favorites"` - Favorites list screen
  - `"settings"` - Settings screen
  - `"auth"` - Authentication screen
  - `"onboarding"` - Onboarding flow
  - `"splash_screen"` - Initial splash screen
  - `"paywall"` - Paywall/subscription screen
  - `"manage_account"` - Manage account screen
  - `"notifications"` - Notifications settings screen

**Word Opened From List `source` Values:**
- `"favorites"` - Opened from favorites list
- `"history"` - Opened from recent searches on home screen
- `"search_results"` - Opened from search results
- `"word_of_day"` - Opened from word of the day on home screen
- `"home_suggestion"` - Opened from suggested words on home screen

#### Review Banner Events

| Event Name                      | Parameters                                    | When to Trigger                               |
|---------------------------------|-----------------------------------------------|-----------------------------------------------|
| `review_prompt_shown`           | `launch_count: Int`, `trigger_source: String` | When review prompt is displayed to user       |
| `review_prompt_rate_clicked`    | `trigger_source: String`                      | When user clicks "Rate App" button            |
| `review_prompt_not_now_clicked` | `trigger_source: String`                      | When user clicks "Not Now" button             |
| `review_prompt_dismissed`       | `trigger_source: String`                      | When user dismisses prompt (back/outside tap) |

**Review Banner Parameters:**
- `trigger_source`: Either `"favorites"` or `"settings"` (which tab triggered the prompt)
- `launch_count`: Number of app launches when prompt was shown

#### Update Banner Events

| Event Name               | Parameters                                            | When to Trigger                             |
|--------------------------|-------------------------------------------------------|---------------------------------------------|
| `update_banner_shown`    | `current_version: String`, `required_version: String` | When forced update banner is displayed      |
| `update_banner_clicked`  | `current_version: String`, `required_version: String` | When user clicks update button              |
| `update_check_performed` | `current_version: String`, `update_required: Boolean` | When version check is executed on app start |

**Update Banner Parameters:**
- `current_version`: Current app version (e.g., "1.0")
- `required_version`: Minimum required version from remote config (e.g., "1.1")
- `update_required`: Boolean indicating if update is mandatory

#### Settings/Profile Events

| Event Name                          | Parameters                           | When to Trigger                                       |
|-------------------------------------|--------------------------------------|-------------------------------------------------------|
| `settings_language_changed`         | `language_from: String`, `language_to: String` | When user changes app language                        |
| `settings_notifications_clicked`    | `user_authenticated: Boolean`        | When user clicks notifications settings               |
| `settings_manage_account_clicked`   | `user_authenticated: Boolean`        | When user clicks manage account                       |
| `settings_privacy_policy_clicked`   | —                                    | When user opens privacy policy                        |
| `settings_help_center_clicked`      | —                                    | When user clicks help center                         |
| `settings_sign_in_clicked`          | —                                    | When user clicks sign in from settings               |
| `settings_sign_out_clicked`         | —                                    | When user clicks sign out                            |

**Settings Parameters:**
- `language_from`/`language_to`: Language codes (e.g., "English", "Spanish")
- `user_authenticated`: Whether user is logged in when accessing the setting

#### Authentication Flow Events

| Event Name                     | Parameters                                              | When to Trigger                                    |
|--------------------------------|---------------------------------------------------------|----------------------------------------------------|
| `auth_screen_shown`            | `auth_mode: String`                                     | When authentication screen is displayed            |
| `auth_mode_switched`           | `auth_mode: String`                                     | When user switches between sign in/up modes       |
| `auth_email_login_attempted`   | `auth_method: String`, `auth_mode: String`              | When user attempts email/password login           |
| `auth_email_login_success`     | `auth_method: String`, `auth_mode: String`              | When email/password login succeeds                |
| `auth_email_login_failed`      | `auth_method: String`, `auth_mode: String`, `error_type: String` | When email/password login fails                   |
| `auth_google_login_attempted`  | `auth_method: String`, `is_form_valid: Boolean`         | When user attempts Google login                   |
| `auth_google_login_success`    | `auth_method: String`                                   | When Google login succeeds                        |
| `auth_google_login_failed`     | `auth_method: String`, `error_type: String`, `error_cause: String` | When Google login fails                           |
| `auth_form_validation_error`   | `error_type: String`, `error_field_value: String`       | When form validation errors occur                 |
| `auth_screen_closed`           | `auth_mode: String`                                     | When user closes authentication screen            |

#### Google Auth Fallback Events

| Event Name                      | Parameters        | When to Trigger                              |
|---------------------------------|-------------------|----------------------------------------------|
| `google_auth_fallback_shown`    | `error_type: String` | When Google auth fallback sheet is displayed |
| `google_auth_settings_opened`   | —                 | When user opens device settings from fallback|
| `google_auth_switched_to_email` | —                 | When user switches to email auth from fallback|

**Google Auth Fallback `error_type` Values:**
- `"no_account"` - `GoogleCredentialsNotFoundError` was thrown (no Google account on device)
- `"credentials_not_found"` - Credentials-related error detected from error message patterns (e.g., "No credentials available", "Cannot find a matching credential")

**Google Auth `auth_google_login_failed` `error_type` Values:**
- `"null_data"` - Google returned null data (unhandled error)
- `"configuration_error"` - SHA-1 or Client ID misconfiguration
- `"unsupported_device"` - Device doesn't support Google Sign-In
- `"interrupted"` - Sign-in was interrupted, user can retry

**Authentication Parameters:**
- `auth_mode`: Either `"sign_in"` or `"sign_up"`
- `auth_method`: Either `"email"` or `"google"`
- `error_type`: Type of error that occurred (e.g., "invalid_email", "network_error")
- `is_form_valid`: Whether the form was valid when Google login was attempted
- `error_cause`: Detailed error cause information for debugging
- `error_field_value`: The field value that caused validation error (for analytics)

#### Onboarding Flow Events

| Event Name                           | Parameters                                                    | When to Trigger                                        |
|--------------------------------------|---------------------------------------------------------------|---------------------------------------------------------|
| `onboarding_started`                 | —                                                             | When user enters onboarding flow                       |
| `onboarding_step_viewed`             | `step_name: String`, `step_index: Int`                       | When a specific onboarding step is displayed           |
| `onboarding_step_completed`          | `step_name: String`, `step_index: Int`, `completion_time: Long` | When user successfully completes a step               |
| `onboarding_navigation_clicked`      | `button_type: String`, `current_step: String`, `action: String` | When user clicks navigation buttons                    |
| `onboarding_permission_requested`    | `permission_type: String`, `is_required: Boolean`            | When user requests a permission                        |
| `onboarding_permission_granted`      | `permission_type: String`, `is_required: Boolean`            | When permission is actually granted by system          |
| `onboarding_permission_denied`       | `permission_type: String`, `is_required: Boolean`            | When permission is denied by user                      |
| `onboarding_permission_settings_opened` | `permission_type: String`                                   | When user opens app settings for a permission          |
| `onboarding_completed`               | `total_time: Long`, `steps_completed: Int`, `permissions_granted: List<String>` | When user completes entire onboarding flow            |
| `onboarding_skipped`                 | `current_step: String`, `step_index: Int`, `total_time: Long` | When user skips onboarding at any step                |
| `onboarding_abandoned`               | `current_step: String`, `step_index: Int`, `total_time: Long` | When user exits onboarding without completing         |
| `onboarding_try_search_completed`    | `word: String`, `method: String`, `suggestion_position: Int?`, `time_on_step_ms: Long` | When user completes the Try Search step (success only) |
| `onboarding_try_search_skipped`      | `time_on_step_ms: Long`                                       | When user skips the Try Search step                   |
| `onboarding_try_search_request_started` | `attempt_id: String`, `entry_id: String`, `query_length: Int`, `method: String`, `retry_count: Int` | When user submits a search on the Try Search step |
| `onboarding_try_search_request_finished` | `attempt_id: String`, `entry_id: String`, `success: Boolean`, `latency_ms: Long`, `error_type: String?`, `retry_count: Int` | When search request completes (success or failure) |
| `onboarding_try_search_error_shown` | `attempt_id: String`, `entry_id: String`, `error_type: String` | When an error message is displayed to user |
| `onboarding_try_search_cta_enabled` | `attempt_id: String`, `entry_id: String` | When Next button becomes enabled after successful search |
| `onboarding_try_search_exit` | `entry_id: String`, `exit_reason: String`, `time_on_step_ms: Long` | When user leaves the Try Search step |

**Note on Try Search Analytics:**
- **Search attempt**: Fires `word_searched` with `search_source="onboarding_try_search"` immediately when search completes (both success and failure)
  - `result_found=true` — word found, user sees definition
  - `result_found=false` — word not found, user sees error
- **Step completion**: Fires `onboarding_try_search_completed` only when user clicks Continue after successful search

This allows measuring:
- Search success rate during onboarding
- Drop-off between seeing result and clicking Continue
- Which words users search during onboarding

**Error Type → UI Mapping:**
- `not_found` → "Word not found. Try another one!" + suggestion chips
- `network` → "No internet connection..." + Retry button + suggestion chips
- `timeout` → "The search timed out..." + Retry button + suggestion chips
- `server` → "Something went wrong..." + Retry button + suggestion chips
- `cancelled` → No UI change, no analytics events fired (CancellationException is re-thrown before any tracking)

**Cancellation Handling:**
- `CancellationException` is caught separately and re-thrown — no analytics events are fired
- `error_type=cancelled` is not used in practice (cancellation exits the coroutine before tracking)
- This prevents false `result_found=false` events when user navigates away mid-search

**Anti-Freeze Behavior:**
- Client-side timeout: 20 seconds. After timeout, `error_type=timeout` is shown.
- After 3 seconds of loading, "This is taking longer than usual..." message appears.
- Skip button is always available in the navigation bar.

#### Home Suggestions Events

| Event Name                           | Parameters                                                    | When to Trigger                                        |
|--------------------------------------|---------------------------------------------------------------|---------------------------------------------------------|
| `home_suggestion_tapped`             | `word: String`, `position: Int`                               | When user taps a suggested word on home screen         |
| `home_suggestions_shown`             | `words_count: Int`                                            | When suggested words section is displayed              |
| `home_screen_abandoned`              | `session_duration_ms: Long`, `suggestions_visible: Boolean`, `any_interaction: Boolean` | When user leaves home screen without interaction       |

> **Emission condition:** `home_suggestion_tapped` and `home_suggestions_shown` fire **only when recent searches are empty** in the current `v2` UI (and the historical `v1` implementation). The Suggested Words block renders in place of recent searches, not alongside them. Treat the count of these events as a proxy for "users without history on the home screen" rather than a measure of the suggestions UI itself. `home_screen_abandoned` fires regardless of which footer block was shown. Android 1.4.1 ships V2 to everyone; there is no concurrent V1 control cohort.

#### First Search Celebration Events

| Event Name                           | Parameters                                                    | When to Trigger                                        |
|--------------------------------------|---------------------------------------------------------------|---------------------------------------------------------|
| `first_search_celebration_shown`     | `search_source: String`, `time_since_install_ms: Long`        | When the first search celebration toast is displayed   |

#### Second Search Events (Habit Formation)

| Event Name                           | Parameters                                                    | When to Trigger                                        |
|--------------------------------------|---------------------------------------------------------------|---------------------------------------------------------|
| `second_search_completed`            | `first_search_source: String`, `time_since_first_ms: Long`    | When user completes their second search                |

**Onboarding Parameters:**
- `step_name`: Step identifier (`"welcome"`, `"permissions"`, `"try_search"`, `"final"`)
- `step_index`: Zero-based step position (0, 1, 2, 3)
- `method`: How search was performed in Try Search step (`"typed"` or `"suggestion_tap"`)
- `suggestion_position`: Position of tapped suggestion (0-indexed), null if typed
- `time_on_step_ms`: Time spent on the step in milliseconds
- `button_type`: Navigation button type (`"back"`, `"next"`, `"skip"`, `"complete"`)
- `action`: Specific action taken (`"previous_step"`, `"next_step"`, `"skip_onboarding"`, `"complete_onboarding"`)
- `permission_type`: Permission identifier (`"notifications"`, `"internet"`)
- `is_required`: Whether the permission is marked as required
- `completion_time`/`total_time`: Time spent in milliseconds
- `steps_completed`: Total number of steps user went through
- `permissions_granted`: List of permission types that were granted
- `attempt_id`: UUID generated per search attempt (typed or suggestion tap)
- `entry_id`: UUID generated when user enters the Try Search step (one per step visit)
- `query_length`: Length of the search query string
- `success`: Whether the search returned a valid result (Boolean)
- `latency_ms`: Time from request start to response in milliseconds
- `error_type`: Type of error (`"not_found"`, `"network"`, `"timeout"`, `"server"`, `"cancelled"`, `"unknown"`)
- `retry_count`: Number of Retry button taps for this query (0 = first attempt). Only incremented by tapping the Retry button — manually re-submitting the same word resets to 0
- `exit_reason`: How user left the step (`"next"`, `"skip"`, `"back"`)

**Home & Search Parameters:**
- `words_count`: Number of suggested words displayed
- `search_source`: Source of the search/word lookup:
  - `"search_bar"` - Direct search from search screen
  - `"home_paste_clipboard"` - Search opened via the home "Paste from clipboard" CTA (initial query auto-run)
  - `"home_suggestion"` - Tapped suggested word on home screen
  - `"history"` - Tapped word from recent searches on home screen
  - `"favorites"` - Opened word from favorites list
  - `"word_details"` - Clicked related word in word details
  - `"onboarding_try_search"` - Search during onboarding try search step
  - `"unknown"` - Fallback when source cannot be determined
- `is_first_search`: Whether this is the user's first search (Boolean)
- `time_since_install_ms`: Time since app installation in milliseconds
- `first_search_source`: Source of the user's first search
- `time_since_first_ms`: Time between first and second search in milliseconds
- `session_duration_ms`: Time spent on a screen in milliseconds
- `suggestions_visible`: Whether suggested words section was visible (Boolean)
- `any_interaction`: Whether user had any interaction on screen (Boolean)

---

### 2. User Properties

| Property Name           | Type     | Description                                                                                      |
|-------------------------|----------|--------------------------------------------------------------------------------------------------|
| `has_favorites`         | Boolean  | Whether the user has any words in favorites                                                      |
| `words_searched_count`  | Integer  | Total number of words searched by the user                                                       |
| `home_ui_variant`       | String   | Home/Search UI version, set in `RootComponent.init`. Always `"v2"` for Android 1.4.1, which ships V2 to every user; `"v1"` is historical. Not a Remote Config A/B assignment. |
| `app_version`           | String   | Set automatically by Firebase                                                                    |

---

### 3. Analytics Providers

| Platform | Provider           | Implementation Status | Features                                        |
|----------|--------------------|-----------------------|-------------------------------------------------|
| Android  | Amplitude          | ✅ Complete            | Privacy-compliant device ID, automatic sessions |
| Android  | Firebase Analytics | ✅ Complete            | Google ecosystem integration                    |
| iOS      | Amplitude          | ⚠️ Placeholder        | Logs events to console (requires SDK)           |

---

### 4. User Identification Strategy

| User State    | Identifier Type  | Format             | Management                        |
|---------------|------------------|--------------------|-----------------------------------|
| Authenticated | Firebase User ID | `{firebaseUserId}` | Auto-set on login                 |
| Anonymous     | Device ID        | `{deviceId}`       | Use device id by DeviceIdProvider |

**Device ID Priority (Android):**
1. Advertising ID (user-resettable, respects opt-out)
2. App Set ID (privacy-friendly, 13-month cycle)
3. Firebase Installation ID (app-scoped)
4. Random UUID (fallback)

---

### 5. Implementation Guidelines

- ✅ `snake_case` naming conventions implemented
- ✅ Centralized analytics logic via `AnalyticsEvents`
- ✅ Multi-provider facade pattern
- ✅ Privacy-compliant device identification
- ✅ Automatic user state management
- ✅ Error handling and graceful degradation

---

### 6. Configuration Requirements

**Required Setup:**
- `local.properties` with AMPLITUDE_API_KEY
- Firebase configuration (`google-services.json`)
- Koin modules registered in platform applications

**Dependencies:**
- `firebase-installations` for Installation ID
- `play-services-ads-identifier` for Advertising ID  
- `play-services-appset` for App Set ID
- `amplitude-android` for Amplitude SDK
- `play-services-review` for Google Play In-App Review (update/review banners)

**New Remote Config Keys:**
- `force_update_enabled` (Boolean) - Controls forced update banner
- `min_required_version` (String) - Minimum app version required
- `update_title`, `update_message`, `update_button_text` (String) - Update banner customization