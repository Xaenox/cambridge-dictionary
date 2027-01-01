package analytics

import error.domain.toAnalyticsInfo
import io.github.aakira.napier.Napier

/**
 * Constants and methods for tracking analytics events.
 * This class provides a centralized place for analytics tracking.
 */
object AnalyticsEvents {
    // Event Names
    private const val EVENT_WORD_SEARCHED = "word_searched"
    private const val EVENT_WORD_OPENED_FROM_LIST = "word_opened_from_list"
    private const val EVENT_FAVORITE_ADDED = "favorite_added"
    private const val EVENT_FAVORITE_REMOVED = "favorite_removed"
    private const val EVENT_PRONUNCIATION_PLAYED = "pronunciation_played"
    private const val EVENT_RANDOM_WORD_VIEWED = "random_word_viewed"
    private const val EVENT_APP_OPEN = "app_open"
    private const val EVENT_SCREEN_VIEW = "screen_view"
    
    // Review Banner Events
    private const val EVENT_REVIEW_PROMPT_SHOWN = "review_prompt_shown"
    private const val EVENT_REVIEW_PROMPT_RATE_CLICKED = "review_prompt_rate_clicked"
    private const val EVENT_REVIEW_PROMPT_NOT_NOW_CLICKED = "review_prompt_not_now_clicked"
    private const val EVENT_REVIEW_PROMPT_DISMISSED = "review_prompt_dismissed"
    
    // Update Banner Events
    private const val EVENT_UPDATE_BANNER_SHOWN = "update_banner_shown"
    private const val EVENT_UPDATE_BANNER_CLICKED = "update_banner_clicked"
    private const val EVENT_UPDATE_CHECK_PERFORMED = "update_check_performed"
    
    // Settings/Profile Events
    private const val EVENT_SETTINGS_LANGUAGE_CHANGED = "settings_language_changed"
    private const val EVENT_SETTINGS_NOTIFICATIONS_CLICKED = "settings_notifications_clicked"
    private const val EVENT_SETTINGS_MANAGE_ACCOUNT_CLICKED = "settings_manage_account_clicked"
    private const val EVENT_SETTINGS_PRIVACY_POLICY_CLICKED = "settings_privacy_policy_clicked"
    private const val EVENT_SETTINGS_HELP_CENTER_CLICKED = "settings_help_center_clicked"
    private const val EVENT_SETTINGS_SIGN_IN_CLICKED = "settings_sign_in_clicked"
    private const val EVENT_SETTINGS_SIGN_OUT_CLICKED = "settings_sign_out_clicked"
    
    // Auth Flow Events
    private const val EVENT_AUTH_SCREEN_SHOWN = "auth_screen_shown"
    private const val EVENT_AUTH_MODE_SWITCHED = "auth_mode_switched"
    private const val EVENT_AUTH_EMAIL_LOGIN_ATTEMPTED = "auth_email_login_attempted"
    private const val EVENT_AUTH_EMAIL_LOGIN_SUCCESS = "auth_email_login_success"
    private const val EVENT_AUTH_EMAIL_LOGIN_FAILED = "auth_email_login_failed"
    private const val EVENT_AUTH_GOOGLE_LOGIN_ATTEMPTED = "auth_google_login_attempted"
    private const val EVENT_AUTH_GOOGLE_LOGIN_SUCCESS = "auth_google_login_success"
    private const val EVENT_AUTH_GOOGLE_LOGIN_FAILED = "auth_google_login_failed"
    private const val EVENT_AUTH_FORM_VALIDATION_ERROR = "auth_form_validation_error"
    private const val EVENT_AUTH_SCREEN_CLOSED = "auth_screen_closed"
    private const val EVENT_GOOGLE_AUTH_FALLBACK_SHOWN = "google_auth_fallback_shown"
    private const val EVENT_GOOGLE_AUTH_SETTINGS_OPENED = "google_auth_settings_opened"
    private const val EVENT_GOOGLE_AUTH_SWITCHED_TO_EMAIL = "google_auth_switched_to_email"

    // Onboarding Flow Events
    private const val EVENT_ONBOARDING_STARTED = "onboarding_started"
    private const val EVENT_ONBOARDING_STEP_VIEWED = "onboarding_step_viewed"
    private const val EVENT_ONBOARDING_STEP_COMPLETED = "onboarding_step_completed"
    private const val EVENT_ONBOARDING_NAVIGATION_CLICKED = "onboarding_navigation_clicked"
    private const val EVENT_ONBOARDING_PERMISSION_REQUESTED = "onboarding_permission_requested"
    private const val EVENT_ONBOARDING_PERMISSION_GRANTED = "onboarding_permission_granted"
    private const val EVENT_ONBOARDING_PERMISSION_DENIED = "onboarding_permission_denied"
    private const val EVENT_ONBOARDING_PERMISSION_SETTINGS_OPENED = "onboarding_permission_settings_opened"
    private const val EVENT_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val EVENT_ONBOARDING_SKIPPED = "onboarding_skipped"
    private const val EVENT_ONBOARDING_ABANDONED = "onboarding_abandoned"
    private const val EVENT_ONBOARDING_TRY_SEARCH_COMPLETED = "onboarding_try_search_completed"
    private const val EVENT_ONBOARDING_TRY_SEARCH_SKIPPED = "onboarding_try_search_skipped"
    private const val EVENT_ONBOARDING_TRY_SEARCH_REQUEST_STARTED = "onboarding_try_search_request_started"
    private const val EVENT_ONBOARDING_TRY_SEARCH_REQUEST_FINISHED = "onboarding_try_search_request_finished"
    private const val EVENT_ONBOARDING_TRY_SEARCH_ERROR_SHOWN = "onboarding_try_search_error_shown"
    private const val EVENT_ONBOARDING_TRY_SEARCH_CTA_ENABLED = "onboarding_try_search_cta_enabled"
    private const val EVENT_ONBOARDING_TRY_SEARCH_EXIT = "onboarding_try_search_exit"

    // Home Suggestions Events
    private const val EVENT_HOME_SUGGESTION_TAPPED = "home_suggestion_tapped"
    private const val EVENT_HOME_SUGGESTIONS_SHOWN = "home_suggestions_shown"
    private const val EVENT_HOME_SCREEN_ABANDONED = "home_screen_abandoned"

    // First Search Celebration Events
    private const val EVENT_FIRST_SEARCH_CELEBRATION_SHOWN = "first_search_celebration_shown"

    // Second Search Events
    private const val EVENT_SECOND_SEARCH_COMPLETED = "second_search_completed"

    // Parameter Names
    private const val PARAM_WORD = "word"
    private const val PARAM_RESULT_FOUND = "result_found"
    private const val PARAM_SOURCE = "source"
    private const val PARAM_SCREEN_NAME = "screen_name"
    private const val PARAM_LAUNCH_COUNT = "launch_count"
    private const val PARAM_TRIGGER_SOURCE = "trigger_source"
    private const val PARAM_CURRENT_VERSION = "current_version"
    private const val PARAM_REQUIRED_VERSION = "required_version"
    private const val PARAM_UPDATE_REQUIRED = "update_required"
    private const val PARAM_LANGUAGE_FROM = "language_from"
    private const val PARAM_LANGUAGE_TO = "language_to"
    private const val PARAM_USER_AUTHENTICATED = "user_authenticated"
    private const val PARAM_AUTH_MODE = "auth_mode"
    private const val PARAM_ERROR_TYPE = "error_type"
    private const val PARAM_ERROR_CAUSE = "error_cause"
    private const val PARAM_ERROR_FIELD_VALUE = "error_field_value"
    private const val PARAM_ERROR_MESSAGE = "error_message"
    private const val PARAM_AUTH_METHOD = "auth_method"
    private const val PARAM_AUTH_IS_FORM_VALID = "auth_is_form_valid"

    // Onboarding Parameter Names
    private const val PARAM_STEP_NAME = "step_name"
    private const val PARAM_STEP_INDEX = "step_index"
    private const val PARAM_COMPLETION_TIME = "completion_time"
    private const val PARAM_TOTAL_TIME = "total_time"
    private const val PARAM_BUTTON_TYPE = "button_type"
    private const val PARAM_CURRENT_STEP = "current_step"
    private const val PARAM_ACTION = "action"
    private const val PARAM_PERMISSION_TYPE = "permission_type"
    private const val PARAM_IS_REQUIRED = "is_required"
    private const val PARAM_STEPS_COMPLETED = "steps_completed"
    private const val PARAM_PERMISSIONS_GRANTED = "permissions_granted"
    private const val PARAM_METHOD = "method"
    private const val PARAM_POSITION = "position"
    private const val PARAM_ATTEMPT_ID = "attempt_id"
    private const val PARAM_ENTRY_ID = "entry_id"
    private const val PARAM_QUERY_LENGTH = "query_length"
    private const val PARAM_SUCCESS = "success"
    private const val PARAM_LATENCY_MS = "latency_ms"
    private const val PARAM_RETRY_COUNT = "retry_count"
    private const val PARAM_EXIT_REASON = "exit_reason"

    // P0 - Critical Parameters
    private const val PARAM_WORDS_COUNT = "words_count"
    private const val PARAM_SEARCH_SOURCE = "search_source"
    private const val PARAM_IS_FIRST_SEARCH = "is_first_search"

    // P1-P2 - Important Parameters
    private const val PARAM_SUGGESTION_POSITION = "suggestion_position"
    private const val PARAM_TIME_ON_STEP_MS = "time_on_step_ms"
    private const val PARAM_TIME_SINCE_INSTALL_MS = "time_since_install_ms"

    // P3 - Nice to Have Parameters
    private const val PARAM_SESSION_DURATION_MS = "session_duration_ms"
    private const val PARAM_SUGGESTIONS_VISIBLE = "suggestions_visible"
    private const val PARAM_ANY_INTERACTION = "any_interaction"
    private const val PARAM_FIRST_SEARCH_SOURCE = "first_search_source"
    private const val PARAM_TIME_SINCE_FIRST_MS = "time_since_first_ms"

    // User Property Names
    private const val USER_PROP_HAS_FAVORITES = "has_favorites"
    private const val USER_PROP_WORDS_SEARCHED_COUNT = "words_searched_count"
    private const val USER_PROP_HOME_UI_VARIANT = "home_ui_variant"

    /**
     * Track when a user performs a word search.
     * @param analytics The analytics tracker
     * @param word The word that was searched
     * @param resultFound Whether a result was found for the search
     * @param searchSource The source of the search (e.g., "search_bar", "home_paste_clipboard", "home_suggestion", "onboarding_try_search")
     * @param isFirstSearch Whether this is the user's first search
     */
    fun trackWordSearched(
        analytics: AnalyticsTracker,
        word: String,
        resultFound: Boolean,
        searchSource: String = "search_bar",
        isFirstSearch: Boolean = false
    ) {
        try {
            analytics.logEvent(EVENT_WORD_SEARCHED, mapOf(
                PARAM_WORD to word,
                PARAM_RESULT_FOUND to resultFound,
                PARAM_SEARCH_SOURCE to searchSource,
                PARAM_IS_FIRST_SEARCH to isFirstSearch
            ))
            Napier.d("Tracked word_searched event: $word, result found: $resultFound, source: $searchSource, first: $isFirstSearch")
        } catch (e: Exception) {
            Napier.e("Failed to track word_searched event: ${e.message}", e)
        }
    }

    /**
     * Track when a user opens a word from a saved list.
     * @param analytics The analytics tracker
     * @param word The word that was opened
     * @param source The source list ("favorites" or "history")
     */
    fun trackWordOpenedFromList(analytics: AnalyticsTracker, word: String, source: String) {
        try {
            analytics.logEvent(EVENT_WORD_OPENED_FROM_LIST, mapOf(
                PARAM_WORD to word,
                PARAM_SOURCE to source
            ))
            Napier.d("Tracked word_opened_from_list event: $word, source: $source")
        } catch (e: Exception) {
            Napier.e("Failed to track word_opened_from_list event: ${e.message}", e)
        }
    }

    /**
     * Track when a user adds a word to favorites.
     * @param analytics The analytics tracker
     * @param word The word that was added to favorites
     */
    fun trackFavoriteAdded(analytics: AnalyticsTracker, word: String) {
        try {
            analytics.logEvent(EVENT_FAVORITE_ADDED, mapOf(
                PARAM_WORD to word
            ))
            Napier.d("Tracked favorite_added event: $word")
        } catch (e: Exception) {
            Napier.e("Failed to track favorite_added event: ${e.message}", e)
        }
    }

    /**
     * Track when a user removes a word from favorites.
     * @param analytics The analytics tracker
     * @param word The word that was removed from favorites
     */
    fun trackFavoriteRemoved(analytics: AnalyticsTracker, word: String) {
        try {
            analytics.logEvent(EVENT_FAVORITE_REMOVED, mapOf(
                PARAM_WORD to word
            ))
            Napier.d("Tracked favorite_removed event: $word")
        } catch (e: Exception) {
            Napier.e("Failed to track favorite_removed event: ${e.message}", e)
        }
    }

    /**
     * Track when a user taps the pronunciation button.
     * @param analytics The analytics tracker
     * @param word The word that was pronounced
     */
    fun trackPronunciationPlayed(analytics: AnalyticsTracker, word: String) {
        try {
            analytics.logEvent(EVENT_PRONUNCIATION_PLAYED, mapOf(
                PARAM_WORD to word
            ))
            Napier.d("Tracked pronunciation_played event: $word")
        } catch (e: Exception) {
            Napier.e("Failed to track pronunciation_played event: ${e.message}", e)
        }
    }

    /**
     * Track when the "word of the day" is viewed.
     * @param analytics The analytics tracker
     * @param word The random word that was viewed
     */
    fun trackRandomWordViewed(analytics: AnalyticsTracker, word: String) {
        try {
            analytics.logEvent(EVENT_RANDOM_WORD_VIEWED, mapOf(
                PARAM_WORD to word
            ))
            Napier.d("Tracked random_word_viewed event: $word")
        } catch (e: Exception) {
            Napier.e("Failed to track random_word_viewed event: ${e.message}", e)
        }
    }

    /**
     * Track when the app is opened.
     * @param analytics The analytics tracker
     */
    fun trackAppOpen(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_APP_OPEN)
            Napier.d("Tracked app_open event")
        } catch (e: Exception) {
            Napier.e("Failed to track app_open event: ${e.message}", e)
        }
    }

    /**
     * Track when a user opens any major screen.
     * @param analytics The analytics tracker
     * @param screenName The name of the screen that was opened
     */
    fun trackScreenView(analytics: AnalyticsTracker, screenName: String) {
        try {
            analytics.logEvent(EVENT_SCREEN_VIEW, mapOf(
                PARAM_SCREEN_NAME to screenName
            ))
            Napier.d("Tracked screen_view event: $screenName")
        } catch (e: Exception) {
            Napier.e("Failed to track screen_view event: ${e.message}", e)
        }
    }

    /**
     * Set whether the user has any words in favorites.
     * @param analytics The analytics tracker
     * @param hasFavorites Whether the user has any words in favorites
     */
    fun setHasFavorites(analytics: AnalyticsTracker, hasFavorites: Boolean) {
        try {
            analytics.setUserProperties(mapOf(
                USER_PROP_HAS_FAVORITES to hasFavorites
            ))
            Napier.d("Set user property has_favorites: $hasFavorites")
        } catch (e: Exception) {
            Napier.e("Failed to set user property has_favorites: ${e.message}", e)
        }
    }

    /**
     * Set the total number of words searched by the user.
     * @param analytics The analytics tracker
     * @param count The total number of words searched
     */
    fun setWordsSearchedCount(analytics: AnalyticsTracker, count: Int) {
        try {
            analytics.setUserProperties(mapOf(
                USER_PROP_WORDS_SEARCHED_COUNT to count
            ))
            Napier.d("Set user property words_searched_count: $count")
        } catch (e: Exception) {
            Napier.e("Failed to set user property words_searched_count: ${e.message}", e)
        }
    }

    const val HOME_UI_VARIANT_V1 = "v1"
    const val HOME_UI_VARIANT_V2 = "v2"

    /**
     * Set the Home/Search UI version. Release 1.4.1 always reports V2; V1 is historical.
     * @param analytics The analytics tracker
     * @param variant One of [HOME_UI_VARIANT_V1] or [HOME_UI_VARIANT_V2]
     */
    fun setHomeUiVariant(analytics: AnalyticsTracker, variant: String) {
        try {
            analytics.setUserProperties(mapOf(
                USER_PROP_HOME_UI_VARIANT to variant
            ))
            Napier.d("Set user property home_ui_variant: $variant")
        } catch (e: Exception) {
            Napier.e("Failed to set user property home_ui_variant: ${e.message}", e)
        }
    }

    // ========== Review Banner Analytics ==========

    /**
     * Track when the review prompt is shown to the user.
     * @param analytics The analytics tracker
     * @param launchCount The number of times the app has been launched
     * @param triggerSource The source that triggered the review prompt (e.g., "favorites", "settings")
     */
    fun trackReviewPromptShown(analytics: AnalyticsTracker, launchCount: Int, triggerSource: String) {
        try {
            analytics.logEvent(EVENT_REVIEW_PROMPT_SHOWN, mapOf(
                PARAM_LAUNCH_COUNT to launchCount,
                PARAM_TRIGGER_SOURCE to triggerSource
            ))
            Napier.d("Tracked review_prompt_shown event: launch_count=$launchCount, trigger_source=$triggerSource")
        } catch (e: Exception) {
            Napier.e("Failed to track review_prompt_shown event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks "Rate App" in the review prompt.
     * @param analytics The analytics tracker
     * @param triggerSource The source that triggered the review prompt
     */
    fun trackReviewPromptRateClicked(analytics: AnalyticsTracker, triggerSource: String) {
        try {
            analytics.logEvent(EVENT_REVIEW_PROMPT_RATE_CLICKED, mapOf(
                PARAM_TRIGGER_SOURCE to triggerSource
            ))
            Napier.d("Tracked review_prompt_rate_clicked event: trigger_source=$triggerSource")
        } catch (e: Exception) {
            Napier.e("Failed to track review_prompt_rate_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks "Not Now" in the review prompt.
     * @param analytics The analytics tracker
     * @param triggerSource The source that triggered the review prompt
     */
    fun trackReviewPromptNotNowClicked(analytics: AnalyticsTracker, triggerSource: String) {
        try {
            analytics.logEvent(EVENT_REVIEW_PROMPT_NOT_NOW_CLICKED, mapOf(
                PARAM_TRIGGER_SOURCE to triggerSource
            ))
            Napier.d("Tracked review_prompt_not_now_clicked event: trigger_source=$triggerSource")
        } catch (e: Exception) {
            Napier.e("Failed to track review_prompt_not_now_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when the review prompt is dismissed (by tapping outside or back button).
     * @param analytics The analytics tracker
     * @param triggerSource The source that triggered the review prompt
     */
    fun trackReviewPromptDismissed(analytics: AnalyticsTracker, triggerSource: String) {
        try {
            analytics.logEvent(EVENT_REVIEW_PROMPT_DISMISSED, mapOf(
                PARAM_TRIGGER_SOURCE to triggerSource
            ))
            Napier.d("Tracked review_prompt_dismissed event: trigger_source=$triggerSource")
        } catch (e: Exception) {
            Napier.e("Failed to track review_prompt_dismissed event: ${e.message}", e)
        }
    }

    // ========== Update Banner Analytics ==========

    /**
     * Track when the update banner is shown to the user.
     * @param analytics The analytics tracker
     * @param currentVersion The current app version
     * @param requiredVersion The minimum required version
     */
    fun trackUpdateBannerShown(analytics: AnalyticsTracker, currentVersion: String, requiredVersion: String) {
        try {
            analytics.logEvent(EVENT_UPDATE_BANNER_SHOWN, mapOf(
                PARAM_CURRENT_VERSION to currentVersion,
                PARAM_REQUIRED_VERSION to requiredVersion
            ))
            Napier.d("Tracked update_banner_shown event: current=$currentVersion, required=$requiredVersion")
        } catch (e: Exception) {
            Napier.e("Failed to track update_banner_shown event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks the update button in the update banner.
     * @param analytics The analytics tracker
     * @param currentVersion The current app version
     * @param requiredVersion The minimum required version
     */
    fun trackUpdateBannerClicked(analytics: AnalyticsTracker, currentVersion: String, requiredVersion: String) {
        try {
            analytics.logEvent(EVENT_UPDATE_BANNER_CLICKED, mapOf(
                PARAM_CURRENT_VERSION to currentVersion,
                PARAM_REQUIRED_VERSION to requiredVersion
            ))
            Napier.d("Tracked update_banner_clicked event: current=$currentVersion, required=$requiredVersion")
        } catch (e: Exception) {
            Napier.e("Failed to track update_banner_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when an update check is performed.
     * @param analytics The analytics tracker
     * @param currentVersion The current app version
     * @param updateRequired Whether an update is required
     */
    fun trackUpdateCheckPerformed(analytics: AnalyticsTracker, currentVersion: String, updateRequired: Boolean) {
        try {
            analytics.logEvent(EVENT_UPDATE_CHECK_PERFORMED, mapOf(
                PARAM_CURRENT_VERSION to currentVersion,
                PARAM_UPDATE_REQUIRED to updateRequired
            ))
            Napier.d("Tracked update_check_performed event: current=$currentVersion, required=$updateRequired")
        } catch (e: Exception) {
            Napier.e("Failed to track update_check_performed event: ${e.message}", e)
        }
    }

    // ========== Settings/Profile Analytics ==========

    /**
     * Track when user changes language in settings.
     * @param analytics The analytics tracker
     * @param languageFrom The previous language
     * @param languageTo The new language selected
     */
    fun trackSettingsLanguageChanged(analytics: AnalyticsTracker, languageFrom: String, languageTo: String) {
        try {
            analytics.logEvent(EVENT_SETTINGS_LANGUAGE_CHANGED, mapOf(
                PARAM_LANGUAGE_FROM to languageFrom,
                PARAM_LANGUAGE_TO to languageTo
            ))
            Napier.d("Tracked settings_language_changed event: from=$languageFrom, to=$languageTo")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_language_changed event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks notifications settings.
     * @param analytics The analytics tracker
     * @param userAuthenticated Whether user is logged in
     */
    fun trackSettingsNotificationsClicked(analytics: AnalyticsTracker, userAuthenticated: Boolean) {
        try {
            analytics.logEvent(EVENT_SETTINGS_NOTIFICATIONS_CLICKED, mapOf(
                PARAM_USER_AUTHENTICATED to userAuthenticated
            ))
            Napier.d("Tracked settings_notifications_clicked event: authenticated=$userAuthenticated")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_notifications_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks manage account.
     * @param analytics The analytics tracker
     * @param userAuthenticated Whether user is logged in
     */
    fun trackSettingsManageAccountClicked(analytics: AnalyticsTracker, userAuthenticated: Boolean) {
        try {
            analytics.logEvent(EVENT_SETTINGS_MANAGE_ACCOUNT_CLICKED, mapOf(
                PARAM_USER_AUTHENTICATED to userAuthenticated
            ))
            Napier.d("Tracked settings_manage_account_clicked event: authenticated=$userAuthenticated")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_manage_account_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks privacy policy.
     * @param analytics The analytics tracker
     */
    fun trackSettingsPrivacyPolicyClicked(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_SETTINGS_PRIVACY_POLICY_CLICKED)
            Napier.d("Tracked settings_privacy_policy_clicked event")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_privacy_policy_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks help center.
     * @param analytics The analytics tracker
     */
    fun trackSettingsHelpCenterClicked(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_SETTINGS_HELP_CENTER_CLICKED)
            Napier.d("Tracked settings_help_center_clicked event")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_help_center_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks sign in from settings.
     * @param analytics The analytics tracker
     */
    fun trackSettingsSignInClicked(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_SETTINGS_SIGN_IN_CLICKED)
            Napier.d("Tracked settings_sign_in_clicked event")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_sign_in_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks sign out from settings.
     * @param analytics The analytics tracker
     */
    fun trackSettingsSignOutClicked(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_SETTINGS_SIGN_OUT_CLICKED)
            Napier.d("Tracked settings_sign_out_clicked event")
        } catch (e: Exception) {
            Napier.e("Failed to track settings_sign_out_clicked event: ${e.message}", e)
        }
    }

    // ========== Auth Flow Analytics ==========

    /**
     * Track when auth screen is shown to user.
     * @param analytics The analytics tracker
     * @param authMode Whether shown in sign in or sign up mode
     */
    fun trackAuthScreenShown(analytics: AnalyticsTracker, authMode: String) {
        try {
            analytics.logEvent(EVENT_AUTH_SCREEN_SHOWN, mapOf(
                PARAM_AUTH_MODE to authMode
            ))
            Napier.d("Tracked auth_screen_shown event: mode=$authMode")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_screen_shown event: ${e.message}", e)
        }
    }

    /**
     * Track when user switches between sign in and sign up modes.
     * @param analytics The analytics tracker
     * @param authMode The new mode ("sign_in" or "sign_up")
     */
    fun trackAuthModeSwitched(analytics: AnalyticsTracker, authMode: String) {
        try {
            analytics.logEvent(EVENT_AUTH_MODE_SWITCHED, mapOf(
                PARAM_AUTH_MODE to authMode
            ))
            Napier.d("Tracked auth_mode_switched event: mode=$authMode")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_mode_switched event: ${e.message}", e)
        }
    }

    /**
     * Track when user attempts email/password login.
     * @param analytics The analytics tracker
     * @param authMode Whether attempting sign in or sign up
     */
    fun trackAuthEmailLoginAttempted(analytics: AnalyticsTracker, authMode: String) {
        try {
            analytics.logEvent(EVENT_AUTH_EMAIL_LOGIN_ATTEMPTED, mapOf(
                PARAM_AUTH_METHOD to "email",
                PARAM_AUTH_MODE to authMode
            ))
            Napier.d("Tracked auth_email_login_attempted event: mode=$authMode")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_email_login_attempted event: ${e.message}", e)
        }
    }

    /**
     * Track when email/password login succeeds.
     * @param analytics The analytics tracker
     * @param authMode Whether sign in or sign up succeeded
     */
    fun trackAuthEmailLoginSuccess(analytics: AnalyticsTracker, authMode: String) {
        try {
            analytics.logEvent(EVENT_AUTH_EMAIL_LOGIN_SUCCESS, mapOf(
                PARAM_AUTH_METHOD to "email",
                PARAM_AUTH_MODE to authMode
            ))
            Napier.d("Tracked auth_email_login_success event: mode=$authMode")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_email_login_success event: ${e.message}", e)
        }
    }

    /**
     * Track when email/password login fails.
     * @param analytics The analytics tracker
     * @param authMode Whether sign in or sign up failed
     * @param errorType The type of error that occurred
     */
    fun trackAuthEmailLoginFailed(analytics: AnalyticsTracker, authMode: String, errorType: String) {
        try {
            analytics.logEvent(EVENT_AUTH_EMAIL_LOGIN_FAILED, mapOf(
                PARAM_AUTH_METHOD to "email",
                PARAM_AUTH_MODE to authMode,
                PARAM_ERROR_TYPE to errorType
            ))
            Napier.d("Tracked auth_email_login_failed event: mode=$authMode, error=$errorType")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_email_login_failed event: ${e.message}", e)
        }
    }

    /**
     * Track when user attempts Google login.
     * @param analytics The analytics tracker
     */
    fun trackAuthGoogleLoginAttempted(analytics: AnalyticsTracker, isFormValid: Boolean) {
        try {
            analytics.logEvent(EVENT_AUTH_GOOGLE_LOGIN_ATTEMPTED, mapOf(
                PARAM_AUTH_METHOD to "google",
                PARAM_AUTH_IS_FORM_VALID to isFormValid
            ))
            Napier.d("Tracked auth_google_login_attempted event")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_google_login_attempted event: ${e.message}", e)
        }
    }

    /**
     * Track when Google login succeeds.
     * @param analytics The analytics tracker
     */
    fun trackAuthGoogleLoginSuccess(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_AUTH_GOOGLE_LOGIN_SUCCESS, mapOf(
                PARAM_AUTH_METHOD to "google"
            ))
            Napier.d("Tracked auth_google_login_success event")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_google_login_success event: ${e.message}", e)
        }
    }

    /**
     * Track when Google login fails.
     * @param analytics The analytics tracker
     * @param errorType The type of error that occurred
     */
    fun trackAuthGoogleLoginFailed(analytics: AnalyticsTracker, errorType: String, cause: Throwable? = null) {
        try {
            analytics.logEvent(EVENT_AUTH_GOOGLE_LOGIN_FAILED, mapOf(
                PARAM_AUTH_METHOD to "google",
                PARAM_ERROR_TYPE to errorType,
                PARAM_ERROR_CAUSE to (cause?.toAnalyticsInfo() ?: "no cause")
            ))
            Napier.d("Tracked auth_google_login_failed event: error=$errorType")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_google_login_failed event: ${e.message}", e)
        }
    }

    /**
     * Track when form validation errors occur.
     * @param analytics The analytics tracker
     * @param errorType The type of validation error
     */
    fun trackAuthFormValidationError(analytics: AnalyticsTracker, errorType: String, value: String) {
        try {
            analytics.logEvent(EVENT_AUTH_FORM_VALIDATION_ERROR, mapOf(
                PARAM_ERROR_TYPE to errorType,
                PARAM_ERROR_FIELD_VALUE to value
            ))
            Napier.d("Tracked auth_form_validation_error event: error=$errorType")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_form_validation_error event: ${e.message}", e)
        }
    }

    /**
     * Track when user closes auth screen.
     * @param analytics The analytics tracker
     * @param authMode The mode when screen was closed
     */
    fun trackAuthScreenClosed(analytics: AnalyticsTracker, authMode: String) {
        try {
            analytics.logEvent(EVENT_AUTH_SCREEN_CLOSED, mapOf(
                PARAM_AUTH_MODE to authMode
            ))
            Napier.d("Tracked auth_screen_closed event: mode=$authMode")
        } catch (e: Exception) {
            Napier.e("Failed to track auth_screen_closed event: ${e.message}", e)
        }
    }

    /**
     * Track when Google auth fallback bottom sheet is shown.
     * @param analytics The analytics tracker
     * @param errorType The type of error that triggered the fallback
     */
    fun trackGoogleAuthFallbackShown(analytics: AnalyticsTracker, errorType: String) {
        try {
            analytics.logEvent(EVENT_GOOGLE_AUTH_FALLBACK_SHOWN, mapOf(
                PARAM_ERROR_TYPE to errorType
            ))
            Napier.d("Tracked google_auth_fallback_shown event: error=$errorType")
        } catch (e: Exception) {
            Napier.e("Failed to track google_auth_fallback_shown event: ${e.message}", e)
        }
    }

    /**
     * Track when user chooses to open device settings.
     * @param analytics The analytics tracker
     */
    fun trackGoogleAuthSettingsOpened(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_GOOGLE_AUTH_SETTINGS_OPENED, emptyMap())
            Napier.d("Tracked google_auth_settings_opened event")
        } catch (e: Exception) {
            Napier.e("Failed to track google_auth_settings_opened event: ${e.message}", e)
        }
    }

    /**
     * Track when user switches to email authentication.
     * @param analytics The analytics tracker
     */
    fun trackGoogleAuthSwitchedToEmail(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_GOOGLE_AUTH_SWITCHED_TO_EMAIL, emptyMap())
            Napier.d("Tracked google_auth_switched_to_email event")
        } catch (e: Exception) {
            Napier.e("Failed to track google_auth_switched_to_email event: ${e.message}", e)
        }
    }

    // ========== Onboarding Flow Analytics ==========

    /**
     * Track when user enters onboarding flow.
     * @param analytics The analytics tracker
     */
    fun trackOnboardingStarted(analytics: AnalyticsTracker) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_STARTED)
            Napier.d("Tracked onboarding_started event")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_started event: ${e.message}", e)
        }
    }

    /**
     * Track when a specific onboarding step is displayed.
     * @param analytics The analytics tracker
     * @param stepName Step identifier ("welcome", "permissions", "final")
     * @param stepIndex Zero-based step position (0, 1, 2)
     */
    fun trackOnboardingStepViewed(analytics: AnalyticsTracker, stepName: String, stepIndex: Int) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_STEP_VIEWED, mapOf(
                PARAM_STEP_NAME to stepName,
                PARAM_STEP_INDEX to stepIndex
            ))
            Napier.d("Tracked onboarding_step_viewed event: step=$stepName, index=$stepIndex")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_step_viewed event: ${e.message}", e)
        }
    }

    /**
     * Track when user successfully completes a step.
     * @param analytics The analytics tracker
     * @param stepName Step identifier
     * @param stepIndex Zero-based step position
     * @param completionTime Time spent in milliseconds
     */
    fun trackOnboardingStepCompleted(analytics: AnalyticsTracker, stepName: String, stepIndex: Int, completionTime: Long) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_STEP_COMPLETED, mapOf(
                PARAM_STEP_NAME to stepName,
                PARAM_STEP_INDEX to stepIndex,
                PARAM_COMPLETION_TIME to completionTime
            ))
            Napier.d("Tracked onboarding_step_completed event: step=$stepName, index=$stepIndex, time=$completionTime")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_step_completed event: ${e.message}", e)
        }
    }

    /**
     * Track when user clicks navigation buttons.
     * @param analytics The analytics tracker
     * @param buttonType Navigation button type ("back", "next", "skip", "complete")
     * @param currentStep Current step name
     * @param action Specific action taken ("previous_step", "next_step", "skip_onboarding", "complete_onboarding")
     */
    fun trackOnboardingNavigationClicked(analytics: AnalyticsTracker, buttonType: String, currentStep: String, action: String) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_NAVIGATION_CLICKED, mapOf(
                PARAM_BUTTON_TYPE to buttonType,
                PARAM_CURRENT_STEP to currentStep,
                PARAM_ACTION to action
            ))
            Napier.d("Tracked onboarding_navigation_clicked event: button=$buttonType, step=$currentStep, action=$action")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_navigation_clicked event: ${e.message}", e)
        }
    }

    /**
     * Track when user requests a permission.
     * @param analytics The analytics tracker
     * @param permissionType Permission identifier ("notifications", "internet")
     * @param isRequired Whether the permission is marked as required
     */
    fun trackOnboardingPermissionRequested(analytics: AnalyticsTracker, permissionType: String, isRequired: Boolean) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_PERMISSION_REQUESTED, mapOf(
                PARAM_PERMISSION_TYPE to permissionType,
                PARAM_IS_REQUIRED to isRequired
            ))
            Napier.d("Tracked onboarding_permission_requested event: type=$permissionType, required=$isRequired")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_permission_requested event: ${e.message}", e)
        }
    }

    /**
     * Track when permission is actually granted by system.
     * @param analytics The analytics tracker
     * @param permissionType Permission identifier
     * @param isRequired Whether the permission is marked as required
     */
    fun trackOnboardingPermissionGranted(analytics: AnalyticsTracker, permissionType: String, isRequired: Boolean) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_PERMISSION_GRANTED, mapOf(
                PARAM_PERMISSION_TYPE to permissionType,
                PARAM_IS_REQUIRED to isRequired
            ))
            Napier.d("Tracked onboarding_permission_granted event: type=$permissionType, required=$isRequired")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_permission_granted event: ${e.message}", e)
        }
    }

    /**
     * Track when permission is denied by user.
     * @param analytics The analytics tracker
     * @param permissionType Permission identifier
     * @param isRequired Whether the permission is marked as required
     */
    fun trackOnboardingPermissionDenied(analytics: AnalyticsTracker, permissionType: String, isRequired: Boolean) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_PERMISSION_DENIED, mapOf(
                PARAM_PERMISSION_TYPE to permissionType,
                PARAM_IS_REQUIRED to isRequired
            ))
            Napier.d("Tracked onboarding_permission_denied event: type=$permissionType, required=$isRequired")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_permission_denied event: ${e.message}", e)
        }
    }

    /**
     * Track when user opens app settings for a permission.
     * @param analytics The analytics tracker
     * @param permissionType Permission identifier
     */
    fun trackOnboardingPermissionSettingsOpened(analytics: AnalyticsTracker, permissionType: String) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_PERMISSION_SETTINGS_OPENED, mapOf(
                PARAM_PERMISSION_TYPE to permissionType
            ))
            Napier.d("Tracked onboarding_permission_settings_opened event: type=$permissionType")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_permission_settings_opened event: ${e.message}", e)
        }
    }

    /**
     * Track when user completes entire onboarding flow.
     * @param analytics The analytics tracker
     * @param totalTime Total time spent in milliseconds
     * @param stepsCompleted Total number of steps user went through
     * @param permissionsGranted List of permission types that were granted
     */
    fun trackOnboardingCompleted(analytics: AnalyticsTracker, totalTime: Long, stepsCompleted: Int, permissionsGranted: List<String>) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_COMPLETED, mapOf(
                PARAM_TOTAL_TIME to totalTime,
                PARAM_STEPS_COMPLETED to stepsCompleted,
                PARAM_PERMISSIONS_GRANTED to permissionsGranted
            ))
            Napier.d("Tracked onboarding_completed event: time=$totalTime, steps=$stepsCompleted, permissions=$permissionsGranted")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_completed event: ${e.message}", e)
        }
    }

    /**
     * Track when user skips onboarding at any step.
     * @param analytics The analytics tracker
     * @param currentStep Current step name when skipped
     * @param stepIndex Current step index when skipped
     * @param totalTime Total time spent before skipping
     */
    fun trackOnboardingSkipped(analytics: AnalyticsTracker, currentStep: String, stepIndex: Int, totalTime: Long) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_SKIPPED, mapOf(
                PARAM_CURRENT_STEP to currentStep,
                PARAM_STEP_INDEX to stepIndex,
                PARAM_TOTAL_TIME to totalTime
            ))
            Napier.d("Tracked onboarding_skipped event: step=$currentStep, index=$stepIndex, time=$totalTime")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_skipped event: ${e.message}", e)
        }
    }

    /**
     * Track when user exits onboarding without completing (e.g., closes app).
     * @param analytics The analytics tracker
     * @param currentStep Current step name when abandoned
     * @param stepIndex Current step index when abandoned
     * @param totalTime Total time spent before abandoning
     */
    fun trackOnboardingAbandoned(analytics: AnalyticsTracker, currentStep: String, stepIndex: Int, totalTime: Long) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_ABANDONED, mapOf(
                PARAM_CURRENT_STEP to currentStep,
                PARAM_STEP_INDEX to stepIndex,
                PARAM_TOTAL_TIME to totalTime
            ))
            Napier.d("Tracked onboarding_abandoned event: step=$currentStep, index=$stepIndex, time=$totalTime")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_abandoned event: ${e.message}", e)
        }
    }

    /**
     * Track when user completes the Try Search step in onboarding.
     * @param analytics The analytics tracker
     * @param word The word that was searched
     * @param method How the search was performed ("typed" or "suggestion_tap")
     * @param suggestionPosition Position of suggestion if method="suggestion_tap" (0-indexed), null otherwise
     * @param timeOnStepMs Time spent on the step in milliseconds
     */
    fun trackOnboardingTrySearchCompleted(
        analytics: AnalyticsTracker,
        word: String,
        method: String,
        suggestionPosition: Int? = null,
        timeOnStepMs: Long = 0L
    ) {
        try {
            val params = mutableMapOf<String, Any>(
                PARAM_WORD to word,
                PARAM_METHOD to method,
                PARAM_TIME_ON_STEP_MS to timeOnStepMs
            )
            suggestionPosition?.let { params[PARAM_SUGGESTION_POSITION] = it }

            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_COMPLETED, params)
            Napier.d("Tracked onboarding_try_search_completed event: word=$word, method=$method, position=$suggestionPosition, time=$timeOnStepMs")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_completed event: ${e.message}", e)
        }
    }

    /**
     * Track when user skips the Try Search step in onboarding.
     * @param analytics The analytics tracker
     * @param timeOnStepMs Time spent on the step before skipping in milliseconds
     */
    fun trackOnboardingTrySearchSkipped(analytics: AnalyticsTracker, timeOnStepMs: Long = 0L) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_SKIPPED, mapOf(
                PARAM_TIME_ON_STEP_MS to timeOnStepMs
            ))
            Napier.d("Tracked onboarding_try_search_skipped event: time=$timeOnStepMs")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_skipped event: ${e.message}", e)
        }
    }

    // ========== Onboarding Try Search Request Analytics ==========

    /**
     * Track when a search request is started in the onboarding try search step.
     */
    fun trackOnboardingTrySearchRequestStarted(
        analytics: AnalyticsTracker,
        attemptId: String,
        entryId: String,
        queryLength: Int,
        method: String,
        retryCount: Int
    ) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_REQUEST_STARTED, mapOf(
                PARAM_ATTEMPT_ID to attemptId,
                PARAM_ENTRY_ID to entryId,
                PARAM_QUERY_LENGTH to queryLength,
                PARAM_METHOD to method,
                PARAM_RETRY_COUNT to retryCount
            ))
            Napier.d("Tracked onboarding_try_search_request_started: attempt=$attemptId, query_length=$queryLength, method=$method")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_request_started: ${e.message}", e)
        }
    }

    /**
     * Track when a search request finishes (success or failure) in the onboarding try search step.
     */
    fun trackOnboardingTrySearchRequestFinished(
        analytics: AnalyticsTracker,
        attemptId: String,
        entryId: String,
        success: Boolean,
        latencyMs: Long,
        errorType: String?,
        retryCount: Int
    ) {
        try {
            val params = mutableMapOf<String, Any>(
                PARAM_ATTEMPT_ID to attemptId,
                PARAM_ENTRY_ID to entryId,
                PARAM_SUCCESS to success,
                PARAM_LATENCY_MS to latencyMs,
                PARAM_RETRY_COUNT to retryCount
            )
            errorType?.let { params[PARAM_ERROR_TYPE] = it }

            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_REQUEST_FINISHED, params)
            Napier.d("Tracked onboarding_try_search_request_finished: attempt=$attemptId, success=$success, latency=${latencyMs}ms")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_request_finished: ${e.message}", e)
        }
    }

    /**
     * Track when an error is shown to the user in the onboarding try search step.
     */
    fun trackOnboardingTrySearchErrorShown(
        analytics: AnalyticsTracker,
        attemptId: String,
        entryId: String,
        errorType: String
    ) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_ERROR_SHOWN, mapOf(
                PARAM_ATTEMPT_ID to attemptId,
                PARAM_ENTRY_ID to entryId,
                PARAM_ERROR_TYPE to errorType
            ))
            Napier.d("Tracked onboarding_try_search_error_shown: attempt=$attemptId, error_type=$errorType")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_error_shown: ${e.message}", e)
        }
    }

    /**
     * Track when the CTA button becomes enabled in the onboarding try search step.
     */
    fun trackOnboardingTrySearchCtaEnabled(
        analytics: AnalyticsTracker,
        attemptId: String,
        entryId: String
    ) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_CTA_ENABLED, mapOf(
                PARAM_ATTEMPT_ID to attemptId,
                PARAM_ENTRY_ID to entryId
            ))
            Napier.d("Tracked onboarding_try_search_cta_enabled: attempt=$attemptId")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_cta_enabled: ${e.message}", e)
        }
    }

    /**
     * Track when the user exits the onboarding try search step.
     */
    fun trackOnboardingTrySearchExit(
        analytics: AnalyticsTracker,
        entryId: String,
        exitReason: String,
        timeOnStepMs: Long
    ) {
        try {
            analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_EXIT, mapOf(
                PARAM_ENTRY_ID to entryId,
                PARAM_EXIT_REASON to exitReason,
                PARAM_TIME_ON_STEP_MS to timeOnStepMs
            ))
            Napier.d("Tracked onboarding_try_search_exit: entry=$entryId, reason=$exitReason, time=${timeOnStepMs}ms")
        } catch (e: Exception) {
            Napier.e("Failed to track onboarding_try_search_exit: ${e.message}", e)
        }
    }

    // ========== Home Suggestions Analytics ==========

    /**
     * Track when user taps a suggested word on the home screen.
     * @param analytics The analytics tracker
     * @param word The word that was tapped
     * @param position The 0-indexed position of the suggestion in the list
     */
    fun trackHomeSuggestionTapped(analytics: AnalyticsTracker, word: String, position: Int) {
        try {
            analytics.logEvent(EVENT_HOME_SUGGESTION_TAPPED, mapOf(
                PARAM_WORD to word,
                PARAM_POSITION to position
            ))
            Napier.d("Tracked home_suggestion_tapped event: word=$word, position=$position")
        } catch (e: Exception) {
            Napier.e("Failed to track home_suggestion_tapped event: ${e.message}", e)
        }
    }

    /**
     * Track when the home suggestions section is shown.
     * @param analytics The analytics tracker
     * @param wordsCount Number of suggestion words shown
     */
    fun trackHomeSuggestionsShown(analytics: AnalyticsTracker, wordsCount: Int) {
        try {
            analytics.logEvent(EVENT_HOME_SUGGESTIONS_SHOWN, mapOf(
                PARAM_WORDS_COUNT to wordsCount
            ))
            Napier.d("Tracked home_suggestions_shown event: wordsCount=$wordsCount")
        } catch (e: Exception) {
            Napier.e("Failed to track home_suggestions_shown event: ${e.message}", e)
        }
    }

    /**
     * Track when user abandons the home screen without interaction.
     * @param analytics The analytics tracker
     * @param sessionDurationMs Time spent on home screen in milliseconds
     * @param suggestionsVisible Whether suggested words section was visible
     * @param anyInteraction Whether user had any interaction
     */
    fun trackHomeScreenAbandoned(
        analytics: AnalyticsTracker,
        sessionDurationMs: Long,
        suggestionsVisible: Boolean,
        anyInteraction: Boolean
    ) {
        try {
            analytics.logEvent(EVENT_HOME_SCREEN_ABANDONED, mapOf(
                PARAM_SESSION_DURATION_MS to sessionDurationMs,
                PARAM_SUGGESTIONS_VISIBLE to suggestionsVisible,
                PARAM_ANY_INTERACTION to anyInteraction
            ))
            Napier.d("Tracked home_screen_abandoned event: duration=$sessionDurationMs, suggestions=$suggestionsVisible, interaction=$anyInteraction")
        } catch (e: Exception) {
            Napier.e("Failed to track home_screen_abandoned event: ${e.message}", e)
        }
    }

    // ========== First Search Celebration Analytics ==========

    /**
     * Track when the first search celebration toast is shown.
     * @param analytics The analytics tracker
     * @param searchSource The source that triggered the first search
     * @param timeSinceInstallMs Time since app installation in milliseconds
     */
    fun trackFirstSearchCelebrationShown(
        analytics: AnalyticsTracker,
        searchSource: String = "unknown",
        timeSinceInstallMs: Long = 0L
    ) {
        try {
            analytics.logEvent(EVENT_FIRST_SEARCH_CELEBRATION_SHOWN, mapOf(
                PARAM_SEARCH_SOURCE to searchSource,
                PARAM_TIME_SINCE_INSTALL_MS to timeSinceInstallMs
            ))
            Napier.d("Tracked first_search_celebration_shown event: source=$searchSource, timeSinceInstall=$timeSinceInstallMs")
        } catch (e: Exception) {
            Napier.e("Failed to track first_search_celebration_shown event: ${e.message}", e)
        }
    }

    // ========== Second Search Analytics (Habit Formation) ==========

    /**
     * Track when user completes their second search (habit formation tracking).
     * @param analytics The analytics tracker
     * @param firstSearchSource Source of the first search
     * @param timeSinceFirstMs Time since first search in milliseconds
     */
    fun trackSecondSearchCompleted(
        analytics: AnalyticsTracker,
        firstSearchSource: String,
        timeSinceFirstMs: Long
    ) {
        try {
            analytics.logEvent(EVENT_SECOND_SEARCH_COMPLETED, mapOf(
                PARAM_FIRST_SEARCH_SOURCE to firstSearchSource,
                PARAM_TIME_SINCE_FIRST_MS to timeSinceFirstMs
            ))
            Napier.d("Tracked second_search_completed event: firstSource=$firstSearchSource, timeSinceFirst=$timeSinceFirstMs")
        } catch (e: Exception) {
            Napier.e("Failed to track second_search_completed event: ${e.message}", e)
        }
    }
}