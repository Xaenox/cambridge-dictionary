# Analytics Specification for Cambridge Dictionary Mobile App

## Purpose

Comprehensive analytics implementation for the Cambridge Dictionary mobile application (Android & iOS) using **AnalyticsFacade** with multiple analytics providers. The system collects user behavior data while maintaining privacy compliance and supporting cross-platform functionality.

## Requirements

### 1. Events to Track

#### Core App Events

| Event Name              | Parameters                                                  | When to Trigger                             |
|-------------------------|-------------------------------------------------------------|---------------------------------------------|
| `word_searched`         | `word: String`, `result_status: String`, `result_found: Boolean`, `trigger: String`, `query_length: Int`, `search_source: String`, `is_first_search: Boolean`, `error_type: String?` | Once per completed search (see "word_searched semantics" below) |
| `word_details_load_failed` | `word: String`, `search_source: String`, `result_status: String`, `error_type: String?` | When a word details screen cannot load its entry |
| `word_opened_from_list` | `word: String`, `source: String` | When a user opens a word from a saved list  |
| `favorite_added`        | `word: String`                                              | When a user adds a word to favorites        |
| `favorite_removed`      | `word: String`                                              | When a user removes a word from favorites   |
| `pronunciation_played`  | `word: String`                                              | When a user taps the pronunciation button of a word that has audio (since 1.4.2 the Favorites list shows no button and sends nothing for words without audio) |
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

#### `word_searched` semantics (since Android 1.4.2, versionCode 14)

Before 1.4.2 `word_searched` was sent for intermediate input (every pause of the 1 s typing debounce) and, with `result_found = false` and `search_source = "search_bar"`, every time a word details screen failed to load, whatever screen it was opened from. Compare counts and rates only within one app version; 1.4.1 and 1.4.2 numbers are not comparable.

From 1.4.2 exactly one `word_searched` is sent per **completed search**:

- The query is normalized first (trimmed, lowercased). Empty or whitespace-only input is never searched or sent. `word` is always non-empty.
- A search *settles* when its suggestions, or its failure, arrive for the normalized query (after the 1 s typing pause, or at once on the keyboard search action). Settling alone sends nothing.
- A settled search is sent once, with the `trigger` of the first of:
  - `submit`: keyboard search action (if the search is still running, it is sent when it settles);
  - `result_tap`: the user opens a result;
  - `typing_pause`: the user ends the search with the settled result on screen: clears the field, or leaves the screen (back, or the app goes to the background).
  - `retry`: the user taps "Try again" on the error state. Only the failed attempt on screen is sent this way, and only if it was not sent already (for example by `submit`).
- Editing the query to a different normalized query discards an unreported settled search (it was intermediate input). Changing only case or surrounding spaces keeps it.
- "Try again" starts a new search that counts as a keyboard search action: it is sent with `trigger = submit` when it settles. So an unsubmitted failure followed by a successful retry gives two events: `error` / `retry`, then `found` / `submit`. Each failed retry is sent once as `error` / `submit`.
- Home suggestion chips open the word directly: that search completes on the details screen with `trigger = suggestion_tap`, `search_source = "home_suggestion"`.
- Onboarding Try Search sends one event per lookup, with `trigger = submit` or `suggestion_tap`, `search_source = "onboarding_try_search"`.

**Parameters:**
- `result_status`: `found` (at least one result), `not_found` (no results: no suggestions, and the dictionary has no entry for the word, HTTP 404), `error` (network failure, timeout, HTTP 5xx or another non-404 status, unreadable response). An error is never reported as `not_found`.
- `result_found`: kept for continuity, always equal to `result_status == "found"`.
- `trigger`: `submit`, `result_tap`, `typing_pause`, `retry`, `suggestion_tap`. `history` is reserved: recent words open the details screen directly, which is not a search.
- `query_length`: length of the normalized `word`.
- `error_type`: only when `result_status = error`: `network`, `server` or `unknown`.
- `is_first_search`: computed for search-bar searches; `false` for chips and onboarding.

Search-bar searches with `result_status = error` do not increase `words_searched_count` and do not trigger the review prompt.

`word_details_load_failed` replaces the old `word_searched` with `result_found = false` from the details screen. `result_status` is `not_found` for HTTP 404 and `error` otherwise, with `error_type`. As of January 2027 the API answers HTTP 500 for unknown words and for some real words (for example "the"), so those show up as `error` / `server` until the API returns 404. The same applies to search-bar and onboarding searches for words without suggestions.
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
- `"related_word"` - Opened from related words in word details
- `"word_of_day"` - Opened from word of the day on home screen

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
| `onboarding_try_search_completed`    | `word: String`, `method: String`, `suggestion_position: Int?`, `time_on_step_ms: Long` | When user completes the Try Search step               |
| `onboarding_try_search_skipped`      | `time_on_step_ms: Long`                                       | When user skips the Try Search step                   |

#### Home Suggestions Events

| Event Name                           | Parameters                                                    | When to Trigger                                        |
|--------------------------------------|---------------------------------------------------------------|---------------------------------------------------------|
| `home_suggestion_tapped`             | `word: String`, `position: Int`                               | When user taps a suggested word on home screen         |
| `home_suggestions_shown`             | `words_count: Int`                                            | When suggested words section is displayed              |
| `home_screen_abandoned`              | `session_duration_ms: Long`, `suggestions_visible: Boolean`, `any_interaction: Boolean` | When user leaves home screen without interaction       |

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

**Home & Search Parameters:**
- `words_count`: Number of suggested words displayed
- `search_source`: Source of the search/word lookup:
  - `"search_bar"` - Direct search from search screen
  - `"home_suggestion"` - Tapped suggested word on home screen
  - `"history"` - Tapped word from recent searches on home screen
  - `"favorites"` - Opened word from favorites list
  - `"word_details"` - Clicked related word in word details
  - `"onboarding_try_search"` - Search during onboarding try search step
  - `"unknown"` - Fallback when source cannot be determined
- `is_first_search`: Whether this is the user's first search-bar search (Boolean)
- `result_status`, `trigger`, `query_length`, `error_type`: see "word_searched semantics" above
- `time_since_install_ms`: Time since app installation in milliseconds
- `first_search_source`: Source of the user's first search
- `time_since_first_ms`: Time between first and second search in milliseconds
- `session_duration_ms`: Time spent on a screen in milliseconds
- `suggestions_visible`: Whether suggested words section was visible (Boolean)
- `any_interaction`: Whether user had any interaction on screen (Boolean)

---

### 2. User Properties

| Property Name           | Type     | Description                                      |
|-------------------------|----------|--------------------------------------------------|
| `has_favorites`         | Boolean  | Whether the user has any words in favorites      |
| `words_searched_count`  | Integer  | Total number of words searched by the user       |
| `app_version`           | String   | Set automatically by Firebase                    |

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