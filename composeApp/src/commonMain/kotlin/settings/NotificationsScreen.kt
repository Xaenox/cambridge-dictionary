package settings

import dev.xaenox.uilib.components.icons.IconBack
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Colors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import error.domain.ErrorHandler
import notifications.NotificationPermissionHandler
import notifications.NotificationTopicManager
import notifications.NotificationTopicProvider
import utils.AnalyticsScreenProvider
import utils.componentScope
import utils.safeLaunch
import localization.AppStrings
import localization.String

interface NotificationsComponent : AnalyticsScreenProvider {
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
    private val permissionHandler: NotificationPermissionHandler,
    private val errorHandler: ErrorHandler,
    private val onBack: () -> Unit
) : ComponentContext by componentContext, NotificationsComponent {

    private val _settings = MutableValue(NotificationsSettings())
    override val settings: Value<NotificationsSettings> = _settings

    init {
        componentScope.safeLaunch {
            settingsRepository.notificationsSettingsFlow.collect {
                _settings.value = it
            }
        }

        componentScope.safeLaunch(errorHandler = errorHandler) {
            permissionHandler.requestPermission()
        }
    }

    override fun onBackClicked() {
        onBack()
    }

    override fun onSettingChanged(settings: NotificationsSettings) {
        componentScope.safeLaunch(errorHandler = errorHandler) {
            settingsRepository.updateNotificationsSettings(settings)
            notificationTopicManager.updateTopicsState()
        }
    }

    override fun getScreenName(): String = "notifications"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    component: NotificationsComponent,
    modifier: Modifier = Modifier
) {
    val settings by component.settings.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text(String(AppStrings.settings.notifications)) },
            navigationIcon = {
                IconButton(onClick = { component.onBackClicked() }) {
                    Icon(IconBack, contentDescription = String(AppStrings.accessibility.back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors().copy(containerColor = Color.Transparent)
        )

        Spacer(modifier = Modifier.height(16.dp))

        val firstTopic =
            NotificationTopicProvider.topics.first { it.id == NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK }
        val secondTopic =
            NotificationTopicProvider.topics.first { it.id == NotificationTopicProvider.TOPIC_NEW_FEATURES }

        NotificationSettingItem(
            title = firstTopic.title,
            description = firstTopic.description,
            checked = settings.wordOfTheDay,
            onCheckedChange = {
                component.onSettingChanged(settings.copy(wordOfTheDay = it))
            }
        )

        NotificationSettingItem(
            title = secondTopic.title,
            description = secondTopic.description,
            checked = settings.newFeatures,
            onCheckedChange = {
                component.onSettingChanged(settings.copy(newFeatures = it))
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
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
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
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
