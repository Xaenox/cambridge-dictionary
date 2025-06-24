package review

import kotlinx.datetime.Clock
import storage.LocalStorage

class AppReviewManager(
    private val localStorage: LocalStorage,
    private val platformReviewHandler: PlatformReviewHandler
) {
    companion object {
        private const val KEY_LAUNCH_COUNT = "app_launch_count"
        private const val KEY_REVIEW_REQUESTED = "review_requested"
        private const val KEY_REVIEW_DECLINED = "review_declined"
        private const val KEY_FAVORITES_COUNT = "favorites_count"
        private const val KEY_SEARCH_COUNT = "search_count"
        private const val KEY_SESSION_START_TIME = "session_start_time"
        private const val KEY_LAST_REVIEW_PROMPT_TIME = "last_review_prompt_time"
        private const val REQUIRED_LAUNCHES = 2
        private const val REQUIRED_FAVORITES_FOR_REVIEW = 3
        private const val REQUIRED_SEARCHES_FOR_REVIEW = 10
        private const val REQUIRED_SESSION_TIME_MINUTES = 15
        private const val MIN_TIME_BETWEEN_PROMPTS_DAYS = 15
    }
    
    suspend fun onAppLaunched() {
        val currentCount = getLaunchCount()
        setLaunchCount(currentCount + 1)
        recordSessionStart()
    }
    
    suspend fun onWordSearched() {
        val currentCount = getSearchCount()
        setSearchCount(currentCount + 1)
    }
    
    suspend fun onWordAddedToFavorites() {
        val currentCount = getFavoritesCount()
        setFavoritesCount(currentCount + 1)
    }
    
    private suspend fun recordSessionStart() {
        setSessionStartTime(Clock.System.now().toEpochMilliseconds())
    }
    
    private suspend fun hasLongSession(): Boolean {
        val sessionStart = getSessionStartTime()
        if (sessionStart == 0L) return false
        
        val sessionDurationMinutes = (Clock.System.now().toEpochMilliseconds() - sessionStart) / (1000 * 60)
        return sessionDurationMinutes >= REQUIRED_SESSION_TIME_MINUTES
    }
    
    private suspend fun canShowPromptAgain(): Boolean {
        val lastPromptTime = getLastReviewPromptTime()
        if (lastPromptTime == 0L) return true
        
        val daysSinceLastPrompt = (Clock.System.now().toEpochMilliseconds() - lastPromptTime) / (1000 * 60 * 60 * 24)
        return daysSinceLastPrompt >= MIN_TIME_BETWEEN_PROMPTS_DAYS
    }
    
    suspend fun shouldShowReviewPrompt(): Boolean {
        val reviewRequested = getReviewRequested()
        val reviewDeclined = getReviewDeclined()
        
        // Don't show if already requested or declined, unless enough time has passed since decline
        if (reviewRequested) return false
        if (reviewDeclined && !canShowPromptAgain()) return false
        
        return shouldShowBasedOnActivity()
    }
    
    private suspend fun shouldShowBasedOnActivity(): Boolean {
//        val launchCount = getLaunchCount()
        val favoritesCount = getFavoritesCount()
        val searchCount = getSearchCount()
        
        // Multiple criteria for showing review prompt
        return (favoritesCount >= REQUIRED_FAVORITES_FOR_REVIEW) ||
               (searchCount >= REQUIRED_SEARCHES_FOR_REVIEW) ||
               hasLongSession()
                //(launchCount >= REQUIRED_LAUNCHES) ||
    }
    
    suspend fun onReviewPromptShown() {
        setReviewRequested(true)
        setLastReviewPromptTime(Clock.System.now().toEpochMilliseconds())
    }
    
    suspend fun onReviewDeclined() {
        setReviewDeclined(true)
        setLastReviewPromptTime(Clock.System.now().toEpochMilliseconds())
    }
    
    fun requestReview() {
        platformReviewHandler.requestReview()
    }
    
    suspend fun getLaunchCount(): Int {
        return localStorage.getInt(KEY_LAUNCH_COUNT, 0)
    }
    
    private suspend fun setLaunchCount(count: Int) {
        localStorage.putInt(KEY_LAUNCH_COUNT, count)
    }
    
    private suspend fun getReviewRequested(): Boolean {
        return localStorage.getBoolean(KEY_REVIEW_REQUESTED, false)
    }
    
    private suspend fun setReviewRequested(requested: Boolean) {
        localStorage.putBoolean(KEY_REVIEW_REQUESTED, requested)
    }
    
    private suspend fun getReviewDeclined(): Boolean {
        return localStorage.getBoolean(KEY_REVIEW_DECLINED, false)
    }
    
    private suspend fun setReviewDeclined(declined: Boolean) {
        localStorage.putBoolean(KEY_REVIEW_DECLINED, declined)
    }
    
    private suspend fun getFavoritesCount(): Int {
        return localStorage.getInt(KEY_FAVORITES_COUNT, 0)
    }
    
    private suspend fun setFavoritesCount(count: Int) {
        localStorage.putInt(KEY_FAVORITES_COUNT, count)
    }
    
    private suspend fun getSearchCount(): Int {
        return localStorage.getInt(KEY_SEARCH_COUNT, 0)
    }
    
    private suspend fun setSearchCount(count: Int) {
        localStorage.putInt(KEY_SEARCH_COUNT, count)
    }
    
    private suspend fun getSessionStartTime(): Long {
        return localStorage.getLong(KEY_SESSION_START_TIME, 0L)
    }
    
    private suspend fun setSessionStartTime(time: Long) {
        localStorage.putLong(KEY_SESSION_START_TIME, time)
    }
    
    private suspend fun getLastReviewPromptTime(): Long {
        return localStorage.getLong(KEY_LAST_REVIEW_PROMPT_TIME, 0L)
    }
    
    private suspend fun setLastReviewPromptTime(time: Long) {
        localStorage.putLong(KEY_LAST_REVIEW_PROMPT_TIME, time)
    }
}

expect class PlatformReviewHandler() {
    fun requestReview()
}