package components

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import error.domain.ErrorHandler
import kotlinx.datetime.Clock
import settings.SettingsRepository
import update.UpdateManager
import update.UpdateInfo
import utils.AnalyticsScreenProvider
import utils.componentCoroutineScope
import utils.safeLaunch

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
    
    private val componentScope = componentCoroutineScope()
    
    override val state: MutableValue<SplashScreenComponent.State> = 
        MutableValue(SplashScreenComponent.State.Loading)
    
    init {
        recordInstallTimeIfNeeded()
        checkForUpdates()
    }

    private fun recordInstallTimeIfNeeded() {
        componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            if (settingsRepository.getInstallTime() == 0L) {
                settingsRepository.setInstallTime(Clock.System.now().toEpochMilliseconds())
            }
        }
    }

    private fun checkForUpdates() {
        componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
            val updateInfo = loadStartupUpdate()
            if (updateInfo?.isUpdateRequired == true) {
                state.value = SplashScreenComponent.State.UpdateRequired(updateInfo)
            } else {
                checkOnboardingStatus()
            }
        }
    }

    private suspend fun loadStartupUpdate(): UpdateInfo? = try {
        coroutineScope {
            launch { delay(MINIMUM_SPLASH_MILLIS) }
            updateManager.awaitInitialConfig()
        }
        updateManager.checkForUpdate()
    } catch (error: Exception) {
        currentCoroutineContext().ensureActive()
        errorHandler.handle(error, "SplashScreenComponent", showError = false)
        null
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
    companion object {
        private const val MINIMUM_SPLASH_MILLIS = 1_000L
    }
}
