package review

import storage.LocalStorage

class AppReviewManager(
    private val localStorage: LocalStorage,
    private val platformReviewHandler: PlatformReviewHandler
) {
    companion object {
        private const val KEY_LAUNCH_COUNT = "app_launch_count"
        private const val KEY_REVIEW_REQUESTED = "review_requested"
        private const val KEY_REVIEW_DECLINED = "review_declined"
        private const val REQUIRED_LAUNCHES = 2
    }
    
    suspend fun onAppLaunched() {
        val currentCount = getLaunchCount()
        setLaunchCount(currentCount + 1)
    }
    
    suspend fun shouldShowReviewPrompt(): Boolean {
        val launchCount = getLaunchCount()
        val reviewRequested = getReviewRequested()
        val reviewDeclined = getReviewDeclined()
        
        return launchCount > REQUIRED_LAUNCHES && !reviewRequested && !reviewDeclined
    }
    
    suspend fun onReviewPromptShown() {
        setReviewRequested(true)
    }
    
    suspend fun onReviewDeclined() {
        setReviewDeclined(true)
    }
    
    fun requestReview() {
        platformReviewHandler.requestReview()
    }
    
    private suspend fun getLaunchCount(): Int {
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
}

expect class PlatformReviewHandler() {
    fun requestReview()
}