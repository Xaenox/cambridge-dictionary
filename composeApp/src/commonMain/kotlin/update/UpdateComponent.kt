package update

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.SplashScreenComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import remoteconfig.RemoteConfigManager
import utils.Logger

interface UpdateComponent {
    val state: Value<State>

    fun onUpdateClicked()
    fun checkForUpdate()
    fun onDismiss()

    data class State(
        val updateInfo: UpdateInfo? = null,
        val isVisible: Boolean = false,
    )
}

class DefaultUpdateComponent(
    componentContext: ComponentContext,
    private val updateManager: UpdateManager,
    private val remoteConfigManager: RemoteConfigManager,
    private val analytics: AnalyticsTracker
) : UpdateComponent, ComponentContext by componentContext {

    private val _state = MutableValue(UpdateComponent.State())
    override val state: Value<UpdateComponent.State> = _state

    private val scope = CoroutineScope(Dispatchers.Main)

    init {
        scope.launch {
            remoteConfigManager.fetchAndActivate { success ->
                if (success) {
                    checkForUpdate()
                }
            }
        }
    }

    override fun onUpdateClicked() {
        val updateInfo = _state.value.updateInfo
        if (updateInfo != null) {
            AnalyticsEvents.trackUpdateBannerClicked(
                analytics,
                updateInfo.currentVersion,
                updateInfo.requiredVersion
            )
        }
        updateManager.openAppStore()
    }

    override fun checkForUpdate() {
        try {
            val updateInfo = updateManager.checkForUpdate()

            AnalyticsEvents.trackUpdateCheckPerformed(
                analytics,
                updateInfo.currentVersion,
                updateInfo.isUpdateRequired
            )

            // Track banner shown if update is required
            if (updateInfo.isUpdateRequired) {
                AnalyticsEvents.trackUpdateBannerShown(
                    analytics,
                    updateInfo.currentVersion,
                    updateInfo.requiredVersion
                )
            }

            _state.value = _state.value.copy(
                updateInfo = updateInfo,
                isVisible = updateInfo.isUpdateRequired || updateInfo.isUpdateAvailable
            )
        } catch (e: Exception) {
            Logger.e("Failed to check for update", TAG, e)
        }

    }

    override fun onDismiss() {
        val updateInfo = _state.value.updateInfo
        _state.value = _state.value.copy(updateInfo = updateInfo, isVisible = false)
    }

    companion object {
        const val TAG = "UpdateComponent"
    }
}