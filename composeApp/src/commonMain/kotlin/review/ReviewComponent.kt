package review

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

interface ReviewComponent {
    val state: Value<State>
    
    fun onAppLaunched()
    fun onNavigationToTarget()
    fun onReviewClicked()
    fun onNotNowClicked()
    fun dismissReview()
    
    data class State(
        val showReviewPrompt: Boolean = false
    )
}

class DefaultReviewComponent(
    componentContext: ComponentContext,
    private val appReviewManager: AppReviewManager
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
    
    override fun onNavigationToTarget() {
        if (hasNavigatedToTarget) return // Prevent multiple prompts in same session
        
        scope.launch {
            if (appReviewManager.shouldShowReviewPrompt()) {
                hasNavigatedToTarget = true
                _state.value = _state.value.copy(showReviewPrompt = true)
                appReviewManager.onReviewPromptShown()
            }
        }
    }
    
    override fun onReviewClicked() {
        appReviewManager.requestReview()
        dismissReview()
    }
    
    override fun onNotNowClicked() {
        scope.launch {
            appReviewManager.onReviewDeclined()
        }
        dismissReview()
    }
    
    override fun dismissReview() {
        _state.value = _state.value.copy(showReviewPrompt = false)
    }
}