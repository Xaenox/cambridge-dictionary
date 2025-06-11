package components

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import update.UpdateManager
import update.UpdateInfo

interface SplashScreenComponent {
    val state: Value<State>
    
    sealed class State {
        data object Loading : State()
        data class UpdateRequired(val updateInfo: UpdateInfo) : State()
        data object Completed : State()
    }
    
    sealed class Output {
        data object NavigateToHome : Output()
        data object OpenAppStore : Output()
    }
    
    fun onUpdateClicked()
}

class DefaultSplashScreenComponent(
    componentContext: ComponentContext,
    private val updateManager: UpdateManager,
    private val onOutput: (SplashScreenComponent.Output) -> Unit
) : SplashScreenComponent, ComponentContext by componentContext {
    
    private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override val state: MutableValue<SplashScreenComponent.State> = 
        MutableValue(SplashScreenComponent.State.Loading)
    
    init {
        checkForUpdates()
    }
    
    private fun checkForUpdates() {
        componentScope.launch {
            delay(1000) // Show splash for at least 1 second
            
            try {
                val updateInfo = updateManager.checkForUpdate()
                
                if (updateInfo.isUpdateRequired) {
                    state.value = SplashScreenComponent.State.UpdateRequired(updateInfo)
                } else {
                    proceedToHome()
                }
            } catch (e: Exception) {
                // If update check fails, proceed to home
                proceedToHome()
            }
        }
    }
    
    private fun proceedToHome() {
        state.value = SplashScreenComponent.State.Completed
        onOutput(SplashScreenComponent.Output.NavigateToHome)
    }
    
    override fun onUpdateClicked() {
        onOutput(SplashScreenComponent.Output.OpenAppStore)
        updateManager.openAppStore()
    }
}