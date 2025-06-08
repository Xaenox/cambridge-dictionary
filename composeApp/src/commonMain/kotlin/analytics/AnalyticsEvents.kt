package analytics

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

    // User Property Names
    private const val USER_PROP_HAS_FAVORITES = "has_favorites"
    private const val USER_PROP_WORDS_SEARCHED_COUNT = "words_searched_count"

    /**
     * Track when a user performs a word search.
     * @param analytics The analytics tracker
     * @param word The word that was searched
     * @param resultFound Whether a result was found for the search
     */
    fun trackWordSearched(analytics: AnalyticsTracker, word: String, resultFound: Boolean) {
        try {
            analytics.logEvent(EVENT_WORD_SEARCHED, mapOf(
                PARAM_WORD to word,
                PARAM_RESULT_FOUND to resultFound
            ))
            Napier.d("Tracked word_searched event: $word, result found: $resultFound")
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
}