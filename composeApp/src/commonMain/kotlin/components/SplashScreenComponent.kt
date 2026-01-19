package components

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import error.domain.ErrorHandler
import kotlinx.datetime.Clock
import settings.SettingsRepository
import update.UpdateManager
import update.UpdateInfo
import utils.AnalyticsScreenProvider

interface SplashScreenComponent : AnalyticsScreenProvider {
    val state: Value<State>
    
    sealed class State {
        data object Loading : State()
        data class UpdateRequired(val updateInfo: UpdateInfo) : State()
        data object Completed : State()
    }
    
    sealed class Output {
        data object NavigateToHome : Output()
        data object NavigateToOnboarding : Output()
        data object OpenAppStore : Output()
    }
    
    fun onUpdateClicked()
}

class DefaultSplashScreenComponent(
    componentContext: ComponentContext,
    private val updateManager: UpdateManager,
    private val settingsRepository: SettingsRepository,
    private val errorHandler: ErrorHandler,
    private val onOutput: (SplashScreenComponent.Output) -> Unit
) : SplashScreenComponent, ComponentContext by componentContext {
    
    private val componentScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override val state: MutableValue<SplashScreenComponent.State> = 
        MutableValue(SplashScreenComponent.State.Loading)
    
    init {
        recordInstallTimeIfNeeded()
        checkForUpdates()
    }

    private fun recordInstallTimeIfNeeded() {
        componentScope.launch {
            try {
                if (settingsRepository.getInstallTime() == 0L) {
                    settingsRepository.setInstallTime(Clock.System.now().toEpochMilliseconds())
                }
            } catch (e: Exception) {
                // Ignore errors - install time is not critical
            }
        }
    }
    
    private fun checkForUpdates() {
        componentScope.launch {
            delay(1000) // Show splash for at least 1 second
            
            try {
                val updateInfo = updateManager.checkForUpdate()
                
                if (updateInfo.isUpdateRequired) {
                    state.value = SplashScreenComponent.State.UpdateRequired(updateInfo)
                } else {
                    checkOnboardingStatus()
                }
            } catch (e: Exception) {
                componentScope.launch {
                    errorHandler.handle(e, "SplashScreenComponent", showError = false)
                }
                // If update check fails, check onboarding status
                checkOnboardingStatus()
            }
        }
    }
    
    private suspend fun checkOnboardingStatus() {
        val isOnboardingCompleted = settingsRepository.isOnboardingCompleted()
        state.value = SplashScreenComponent.State.Completed

        if (isOnboardingCompleted) {
            onOutput(SplashScreenComponent.Output.NavigateToHome)
        } else {
            onOutput(SplashScreenComponent.Output.NavigateToOnboarding)
        }
    }

    override fun onUpdateClicked() {
        onOutput(SplashScreenComponent.Output.OpenAppStore)
        updateManager.openAppStore()
    }

    override fun getScreenName(): String = "splash_screen"
}