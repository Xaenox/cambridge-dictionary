package update

import analytics.AnalyticsEvents
import analytics.AnalyticsTracker
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import utils.componentCoroutineScope
import utils.safeLaunch
import remoteconfig.RemoteConfigManager

interface UpdateComponent {
    val state: Value<State>

    fun onUpdateClicked()
    fun checkForUpdate()
    fun onDismiss()

    data class State(
        val updateInfo: UpdateInfo? = null,
        val isVisible: Boolean = false,
    ) {
        val isBlocking: Boolean get() = isVisible && updateInfo?.isUpdateRequired == true
    }
}

class DefaultUpdateComponent(
    componentContext: ComponentContext,
    private val updateManager: UpdateManager,
    private val remoteConfigManager: RemoteConfigManager,
    private val analytics: AnalyticsTracker,
    private val errorHandler: ErrorHandler
) : UpdateComponent, ComponentContext by componentContext {

    private val _state = MutableValue(UpdateComponent.State())
    override val state: Value<UpdateComponent.State> = _state

    private val scope = componentCoroutineScope()

    init {
        scope.safeLaunch(errorHandler = errorHandler, showError = false) {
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
        scope.safeLaunch(errorHandler = errorHandler, showError = false) {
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
        }

    }

    override fun onDismiss() {
        if (_state.value.isBlocking) return
        val updateInfo = _state.value.updateInfo
        _state.value = _state.value.copy(updateInfo = updateInfo, isVisible = false)
    }

}