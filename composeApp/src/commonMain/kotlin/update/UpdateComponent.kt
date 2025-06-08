package update

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import remoteconfig.RemoteConfigManager

interface UpdateComponent {
    val state: Value<State>
    
    fun onUpdateClicked()
    fun checkForUpdate()
    
    data class State(
        val updateInfo: UpdateInfo? = null
    )
}

class DefaultUpdateComponent(
    componentContext: ComponentContext,
    private val updateManager: UpdateManager,
    private val remoteConfigManager: RemoteConfigManager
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
        updateManager.openAppStore()
    }
    
    override fun checkForUpdate() {
        val updateInfo = updateManager.checkForUpdate()
        _state.value = _state.value.copy(updateInfo = updateInfo)
    }
}