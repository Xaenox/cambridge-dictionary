package review

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

interface ReviewComponent {
    val state: Value<State>
    
    fun onAppLaunched()
    fun onNavigationToTarget(source: String)
    fun checkForReviewOpportunity(source: String)
    fun onReviewClicked()
    fun onNotNowClicked()
    fun dismissReview()
    
    data class State(
        val showReviewPrompt: Boolean = false,
        val triggerSource: String? = null
    )
}

class DefaultReviewComponent(
    componentContext: ComponentContext,
    private val appReviewManager: AppReviewManager,
    private val analytics: AnalyticsTracker
) : ReviewComponent, ComponentContext by componentContext {
    
    private val _state = MutableValue(ReviewComponent.State())
    override val state: Value<ReviewComponent.State> = _state
    
    private val scope = CoroutineScope(Dispatchers.Main)
    private var hasNavigatedToTarget = false
    
    override fun onAppLaunched() {
        scope.launch {
            appReviewManager.onAppLaunched()
        }
    }
    
    override fun onNavigationToTarget(source: String) {
        checkForReviewOpportunity(source)
    }
    
    override fun checkForReviewOpportunity(source: String) {
        if (hasNavigatedToTarget) return // Prevent multiple prompts in same session
        
        scope.launch {
            if (appReviewManager.shouldShowReviewPrompt()) {
                hasNavigatedToTarget = true
                val launchCount = appReviewManager.getLaunchCount()
                
                _state.value = _state.value.copy(
                    showReviewPrompt = true,
                    triggerSource = source
                )
                
                appReviewManager.onReviewPromptShown()
                AnalyticsEvents.trackReviewPromptShown(analytics, launchCount, source)
            }
        }
    }
    
    override fun onReviewClicked() {
        val triggerSource = _state.value.triggerSource ?: "unknown"
        AnalyticsEvents.trackReviewPromptRateClicked(analytics, triggerSource)
        appReviewManager.requestReview()
        hideReviewPrompt()
    }

    override fun onNotNowClicked() {
        val triggerSource = _state.value.triggerSource ?: "unknown"
        AnalyticsEvents.trackReviewPromptNotNowClicked(analytics, triggerSource)
        scope.launch {
            appReviewManager.onReviewDeclined()
        }
        hideReviewPrompt()
    }

    override fun dismissReview() {
        val triggerSource = _state.value.triggerSource ?: "unknown"
        if (_state.value.showReviewPrompt) {
            AnalyticsEvents.trackReviewPromptDismissed(analytics, triggerSource)
        }
        hideReviewPrompt()
    }

    /**
     * Hides the review prompt without sending analytics event.
     * Used internally after button clicks where specific events are already sent.
     */
    private fun hideReviewPrompt() {
        _state.value = _state.value.copy(
            showReviewPrompt = false,
            triggerSource = null
        )
    }
}