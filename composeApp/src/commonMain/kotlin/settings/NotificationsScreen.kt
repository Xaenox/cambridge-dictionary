package settings

import IconBack
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.launch
import notifications.NotificationTopicManager
import utils.componentScope

interface NotificationsComponent {
    val settings: Value<NotificationsSettings>
    fun onBackClicked()
    fun onSettingChanged(settings: NotificationsSettings)

    sealed interface Output {
        data object OnBackClicked : Output
    }
}

class DefaultNotificationsComponent(
    componentContext: ComponentContext,
    private val settingsRepository: SettingsRepository,
    private val notificationTopicManager: NotificationTopicManager,
    private val onBack: () -> Unit
) : ComponentContext by componentContext, NotificationsComponent {
    
    private val _settings = MutableValue(NotificationsSettings())
    override val settings: Value<NotificationsSettings> = _settings
    
    init {
        componentScope.launch {
            settingsRepository.notificationsSettingsFlow.collect {
                _settings.value = it
            }
        }
    }
    
    override fun onBackClicked() {
        onBack()
    }
    
    override fun onSettingChanged(settings: NotificationsSettings) {
        componentScope.launch {
            settingsRepository.updateNotificationsSettings(settings)
            
            // Update topic subscriptions
            if (settings.wordOfTheDay) {
                notificationTopicManager.subscribeToTopic(NotificationTopicManager.TOPIC_WORD_OF_THE_DAY)
            } else {
                notificationTopicManager.unsubscribeFromTopic(NotificationTopicManager.TOPIC_WORD_OF_THE_DAY)
            }
            
            if (settings.newFeatures) {
                notificationTopicManager.subscribeToTopic(NotificationTopicManager.TOPIC_NEW_FEATURES)
            } else {
                notificationTopicManager.unsubscribeFromTopic(NotificationTopicManager.TOPIC_NEW_FEATURES)
            }
            
            if (settings.weeklyDigest) {
                notificationTopicManager.subscribeToTopic(NotificationTopicManager.TOPIC_WEEKLY_DIGEST)
            } else {
                notificationTopicManager.unsubscribeFromTopic(NotificationTopicManager.TOPIC_WEEKLY_DIGEST)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    component: NotificationsComponent,
    permissionHandler: NotificationPermissionHandler,
    modifier: Modifier = Modifier
) {
    val settings by component.settings.subscribeAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text("Notifications") },
            navigationIcon = {
                IconButton(onClick = { component.onBackClicked() }) {
                    Icon(IconBack, contentDescription = "Back")
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        NotificationSettingItem(
            title = "Word of the Day",
            description = "Get notified about the new word of the day",
            checked = settings.wordOfTheDay,
            onCheckedChange = {
                component.onSettingChanged(settings.copy(wordOfTheDay = it))
            }
        )
        
        NotificationSettingItem(
            title = "New Features",
            description = "Stay updated about new app features and improvements",
            checked = settings.newFeatures,
            onCheckedChange = {
                component.onSettingChanged(settings.copy(newFeatures = it))
            }
        )
        
        NotificationSettingItem(
            title = "Weekly Digest",
            description = "Receive a weekly summary of your learning progress",
            checked = settings.weeklyDigest,
            onCheckedChange = {
                component.onSettingChanged(settings.copy(weeklyDigest = it))
            }
        )
    }
}

@Composable
private fun NotificationSettingItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    permissionHandler: NotificationPermissionHandler
) {
    val isPermissionGranted = remember { 
        permissionHandler.areNotificationsPermissionGranted() 
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = if (isPermissionGranted == false) {
                    "Enable notifications in system settings to receive updates"
                } else {
                    description
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked && isPermissionGranted,
            onCheckedChange = { if (isPermissionGranted) onCheckedChange(it) },
            enabled = isPermissionGranted
        )
    }
}
