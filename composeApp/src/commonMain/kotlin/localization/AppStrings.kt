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
    val googleIcon = StringDesc.resource(Res.string.accessibility_google_icon)
    val appleIcon = StringDesc.resource(Res.string.accessibility_apple_icon)
}