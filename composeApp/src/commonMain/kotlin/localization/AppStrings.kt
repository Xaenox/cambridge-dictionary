package localization

import cambridge_dictionary.composeapp.generated.resources.*
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Centralized access to all app strings using StringDesc wrappers.
 * This allows business layer components to work with localized strings
 * without requiring Compose context.
 */
@OptIn(ExperimentalResourceApi::class)
object AppStrings {
    val auth = AuthStrings
    val onboarding = OnboardingStrings
    val common = CommonStrings
    val navigation = NavigationStrings
    val accessibility = AccessibilityStrings
    val home = HomeStrings
    val search = SearchStrings
    val word = WordStrings
    val settings = SettingsStrings
    val purchases = PurchasesStrings
    val splash = SplashStrings
    val components = ComponentStrings
}

/**
 * Authentication module strings
 */
@OptIn(ExperimentalResourceApi::class)
object AuthStrings {
    val welcome = StringDesc.resource(Res.string.auth_welcome)
    val emailLabel = StringDesc.resource(Res.string.auth_email_label)
    val passwordLabel = StringDesc.resource(Res.string.auth_password_label)
    val signInButton = StringDesc.resource(Res.string.auth_sign_in_button)
    val signUpButton = StringDesc.resource(Res.string.auth_sign_up_button)
    val googleButton = StringDesc.resource(Res.string.auth_google_button)
    val appleButton = StringDesc.resource(Res.string.auth_apple_button)
    val switchToSignIn = StringDesc.resource(Res.string.auth_switch_to_signin)
    val switchToSignUp = StringDesc.resource(Res.string.auth_switch_to_signup)

    // Error messages
    val errorEmailEmpty = StringDesc.resource(Res.string.auth_error_email_empty)
    val errorEmailInvalid = StringDesc.resource(Res.string.auth_error_email_invalid)
    val errorPasswordEmpty = StringDesc.resource(Res.string.auth_error_password_empty)
    val errorPasswordShort = StringDesc.resource(Res.string.auth_error_password_short)

    // Google Auth Fallback
    val googleFailedTitle = StringDesc.resource(Res.string.auth_google_failed_title)
    val googleNoAccount = StringDesc.resource(Res.string.auth_google_no_account)
    val googleChooseContinue = StringDesc.resource(Res.string.auth_google_choose_continue)
    val googleAddAccount = StringDesc.resource(Res.string.auth_google_add_account)
    val googleSettingsDesc = StringDesc.resource(Res.string.auth_google_settings_desc)
    val googleOpenSettings = StringDesc.resource(Res.string.auth_google_open_settings)
    val switchEmailTitle = StringDesc.resource(Res.string.auth_switch_email_title)
    val switchEmailDesc = StringDesc.resource(Res.string.auth_switch_email_desc)
    val continueEmail = StringDesc.resource(Res.string.auth_continue_email)

    // Google Auth Errors
    val errorGoogleConfiguration = StringDesc.resource(Res.string.error_google_configuration)
    val errorGoogleUnsupported = StringDesc.resource(Res.string.error_google_unsupported)
    val errorGoogleInterrupted = StringDesc.resource(Res.string.error_google_interrupted)
    val errorGoogleUnknown = StringDesc.resource(Res.string.error_google_unknown)
}

/**
 * Onboarding module strings
 */
@OptIn(ExperimentalResourceApi::class)
object OnboardingStrings {
    val welcomeTitle = StringDesc.resource(Res.string.onboarding_welcome_title)
    val welcomeSubtitle = StringDesc.resource(Res.string.onboarding_welcome_subtitle)
    val featureDefinitionsTitle = StringDesc.resource(Res.string.onboarding_feature_definitions_title)
    val featureDefinitionsDesc = StringDesc.resource(Res.string.onboarding_feature_definitions_desc)
    val featurePronunciationTitle = StringDesc.resource(Res.string.onboarding_feature_pronunciation_title)
    val featurePronunciationDesc = StringDesc.resource(Res.string.onboarding_feature_pronunciation_desc)
    val featureCollectionTitle = StringDesc.resource(Res.string.onboarding_feature_collection_title)
    val featureCollectionDesc = StringDesc.resource(Res.string.onboarding_feature_collection_desc)
    val finalTitle = StringDesc.resource(Res.string.onboarding_final_title)
    val finalSubtitle = StringDesc.resource(Res.string.onboarding_final_subtitle)
    val finalSyncTitle = StringDesc.resource(Res.string.onboarding_final_sync_title)
    val finalSyncDesc = StringDesc.resource(Res.string.onboarding_final_sync_desc)
    val finalReadyTitle = StringDesc.resource(Res.string.onboarding_final_ready_title)
    val finalReadyDesc = StringDesc.resource(Res.string.onboarding_final_ready_desc)
    val skipButton = StringDesc.resource(Res.string.onboarding_skip_button)
    val tryButton = StringDesc.resource(Res.string.onboarding_try_button)
    val findWordButton = StringDesc.resource(Res.string.onboarding_find_word_button)

    // Features step
    val featuresTitle = StringDesc.resource(Res.string.onboarding_features_title)
    val featuresSubtitle = StringDesc.resource(Res.string.onboarding_features_subtitle)

    // Permissions step
    val permissionsTitle = StringDesc.resource(Res.string.onboarding_permissions_title)
    val permissionsSubtitle = StringDesc.resource(Res.string.onboarding_permissions_subtitle)
    val permissionAllow = StringDesc.resource(Res.string.onboarding_permission_allow)
    val permissionAllowed = StringDesc.resource(Res.string.onboarding_permission_allowed)
    val permissionDenied = StringDesc.resource(Res.string.onboarding_permission_denied)
    val permissionOpenSettings = StringDesc.resource(Res.string.onboarding_permission_open_settings)
    val permissionNotificationsTitle = StringDesc.resource(Res.string.onboarding_permission_notifications_title)
    val permissionNotificationsDesc = StringDesc.resource(Res.string.onboarding_permission_notifications_desc)
    val permissionInternetTitle = StringDesc.resource(Res.string.onboarding_permission_internet_title)
    val permissionInternetDesc = StringDesc.resource(Res.string.onboarding_permission_internet_desc)

    // Try Search step
    val trySearchTitle = StringDesc.resource(Res.string.onboarding_try_search_title)
    val trySearchSubtitle = StringDesc.resource(Res.string.onboarding_try_search_subtitle)
    val trySearchPlaceholder = StringDesc.resource(Res.string.onboarding_try_search_placeholder)
    val trySearchSuggestionHint = StringDesc.resource(Res.string.onboarding_try_search_suggestion_hint)
    val trySearchSuccess = StringDesc.resource(Res.string.onboarding_try_search_success)
    val trySearchErrorNotFound = StringDesc.resource(Res.string.onboarding_try_search_error_not_found)
    val trySearchErrorNetwork = StringDesc.resource(Res.string.onboarding_try_search_error_network)
    val trySearchErrorTimeout = StringDesc.resource(Res.string.onboarding_try_search_error_timeout)
    val trySearchErrorServer = StringDesc.resource(Res.string.onboarding_try_search_error_server)
    val trySearchSlow = StringDesc.resource(Res.string.onboarding_try_search_slow)
    val trySearchRetry = StringDesc.resource(Res.string.onboarding_try_search_retry)
}

/**
 * Navigation strings
 */
@OptIn(ExperimentalResourceApi::class)
object NavigationStrings {
    val home = StringDesc.resource(Res.string.nav_home)
    val favorites = StringDesc.resource(Res.string.nav_favorites)
    val settings = StringDesc.resource(Res.string.nav_settings)
}

/**
 * Common action strings
 */
@OptIn(ExperimentalResourceApi::class)
object CommonStrings {
    val close = StringDesc.resource(Res.string.common_close)
    val save = StringDesc.resource(Res.string.common_save)
    val cancel = StringDesc.resource(Res.string.common_cancel)
    val back = StringDesc.resource(Res.string.common_back)
    val next = StringDesc.resource(Res.string.common_next)
    val skip = StringDesc.resource(Res.string.common_skip)
}

/**
 * Accessibility strings
 */
@OptIn(ExperimentalResourceApi::class)
object AccessibilityStrings {
    val close = StringDesc.resource(Res.string.accessibility_close)
    val back = StringDesc.resource(Res.string.accessibility_back)
    val profilePicture = StringDesc.resource(Res.string.accessibility_profile_picture)
    val appLogo = StringDesc.resource(Res.string.accessibility_app_logo)
    val googleIcon = StringDesc.resource(Res.string.accessibility_google_icon)
    val appleIcon = StringDesc.resource(Res.string.accessibility_apple_icon)
    val playPronunciation = StringDesc.resource(Res.string.accessibility_play_pronunciation)
}

/**
 * Home screen strings
 */
@OptIn(ExperimentalResourceApi::class)
object HomeStrings {
    val title = StringDesc.resource(Res.string.home_title)
    val searchPlaceholder = StringDesc.resource(Res.string.home_search_placeholder)
    val wordOfDay = StringDesc.resource(Res.string.home_word_of_day)
    val dailyQuiz = StringDesc.resource(Res.string.home_daily_quiz)
    val recentSearches = StringDesc.resource(Res.string.home_recent_searches)
    val recentSearchesEmpty = StringDesc.resource(Res.string.home_recent_searches_empty)
    val tryTheseWords = StringDesc.resource(Res.string.home_try_these_words)
    val searchFocusTitle = StringDesc.resource(Res.string.home_search_focus_title)
    val searchFocusSubtitle = StringDesc.resource(Res.string.home_search_focus_subtitle)
    val searchFocusRecentLabel = StringDesc.resource(Res.string.home_search_focus_recent_label)
    val pasteFromClipboard = StringDesc.resource(Res.string.home_paste_from_clipboard)
    val pasteAction = StringDesc.resource(Res.string.home_paste_action)
}

/**
 * Search strings
 */
@OptIn(ExperimentalResourceApi::class)
object SearchStrings {
    val placeholder = StringDesc.resource(Res.string.search_placeholder)
    val errorConnection = StringDesc.resource(Res.string.search_error_connection)
    val noResults = StringDesc.resource(Res.string.search_no_results)
    val recentLabel = StringDesc.resource(Res.string.search_recent_label)
}

/**
 * Word details strings
 */
@OptIn(ExperimentalResourceApi::class)
object WordStrings {
    val relatedWords = StringDesc.resource(Res.string.word_related_words)
    val examples = StringDesc.resource(Res.string.word_examples)
    val noExamples = StringDesc.resource(Res.string.word_no_examples)
    val addToFavorites = StringDesc.resource(Res.string.word_add_to_favorites)
    val removeFromFavorites = StringDesc.resource(Res.string.word_remove_from_favorites)
    val firstSearchCelebration = StringDesc.resource(Res.string.word_first_search_celebration)
}

/**
 * Settings strings
 */
@OptIn(ExperimentalResourceApi::class)
object SettingsStrings {
    val title = StringDesc.resource(Res.string.settings_title)
    val account = StringDesc.resource(Res.string.settings_account)
    val languageSelect = StringDesc.resource(Res.string.settings_language_select)
    val notifications = StringDesc.resource(Res.string.settings_notifications)
    val about = StringDesc.resource(Res.string.settings_about)
    val privacyPolicy = StringDesc.resource(Res.string.settings_privacy_policy)
    val helpCenter = StringDesc.resource(Res.string.settings_help_center)
    val manageAccount = StringDesc.resource(Res.string.settings_manage_account)
    val signIn = StringDesc.resource(Res.string.settings_sign_in)
    val logOut = StringDesc.resource(Res.string.settings_log_out)
    val deleteAccount = StringDesc.resource(Res.string.settings_delete_account)
    val languageSelected = StringDesc.resource(Res.string.settings_language_selected)

    fun language(language: String) = StringDesc.resource(Res.string.settings_language, language)
}

/**
 * Purchases strings
 */
@OptIn(ExperimentalResourceApi::class)
object PurchasesStrings {
    val restore = StringDesc.resource(Res.string.purchases_restore)
    val upgradeTitle = StringDesc.resource(Res.string.purchases_upgrade_title)
    val premiumFeatures = StringDesc.resource(Res.string.purchases_premium_features)
    val unlimitedSearchesTitle = StringDesc.resource(Res.string.purchases_unlimited_searches_title)
    val unlimitedSearchesDesc = StringDesc.resource(Res.string.purchases_unlimited_searches_desc)
    val audioPronunciationTitle = StringDesc.resource(Res.string.purchases_audio_pronunciation_title)
    val audioPronunciationDesc = StringDesc.resource(Res.string.purchases_audio_pronunciation_desc)
    val advancedDefinitionsTitle = StringDesc.resource(Res.string.purchases_advanced_definitions_title)
    val advancedDefinitionsDesc = StringDesc.resource(Res.string.purchases_advanced_definitions_desc)
    val customWordListsTitle = StringDesc.resource(Res.string.purchases_custom_word_lists_title)
    val customWordListsDesc = StringDesc.resource(Res.string.purchases_custom_word_lists_desc)
    val offlineAccessTitle = StringDesc.resource(Res.string.purchases_offline_access_title)
    val offlineAccessDesc = StringDesc.resource(Res.string.purchases_offline_access_desc)
}

/**
 * Splash screen strings
 */
@OptIn(ExperimentalResourceApi::class)
object SplashStrings {
    fun version(version: String) = StringDesc.resource(Res.string.splash_version, version)
}

/**
 * Component strings
 */
@OptIn(ExperimentalResourceApi::class)
object ComponentStrings {
    val searchWord = StringDesc.resource(Res.string.button_search_word)
    val translate = StringDesc.resource(Res.string.button_translate)
    val favorites = StringDesc.resource(Res.string.button_favorites)
    val history = StringDesc.resource(Res.string.button_history)
    val dictionary = StringDesc.resource(Res.string.button_dictionary)
}
