package settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString

interface SettingsRepository {
    suspend fun setLanguage(language: Language)
    suspend fun getLanguage(): Language
    val languageFlow: Flow<Language>
    suspend fun getCurrentPlan(): Plan = Plan.Free
    
    suspend fun getNotificationsSettings(): NotificationsSettings
    suspend fun updateNotificationsSettings(settings: NotificationsSettings)
    val notificationsSettingsFlow: Flow<NotificationsSettings>
}

class DefaultSettingsRepository(
    private val settings: com.russhwolf.settings.Settings
) : SettingsRepository, CoroutineScope {
    private val job = SupervisorJob()
    override val coroutineContext = Dispatchers.Default + job
    
    private val _languageFlow = MutableStateFlow(Language.ENGLISH)
    override val languageFlow = _languageFlow.asStateFlow()
    
    private val _notificationsSettingsFlow = MutableStateFlow(NotificationsSettings())
    override val notificationsSettingsFlow = _notificationsSettingsFlow.asStateFlow()

    companion object {
        private const val LANGUAGE_KEY = "app_language"
        private const val NOTIFICATIONS_SETTINGS_KEY = "notifications_settings"
    }

    fun cleanup() {
        job.cancel()
    }

    override suspend fun setLanguage(language: Language) {
        withContext(Dispatchers.IO) {
            settings.putString(LANGUAGE_KEY, language.code)
            _languageFlow.value = language
        }
    }

    override suspend fun getLanguage(): Language {
        return withContext(Dispatchers.IO) {
            try {
                val languageCode = settings.getString(LANGUAGE_KEY, Language.ENGLISH.code)
                Language.fromCode(languageCode)
            } catch (e: Exception) {
                Language.ENGLISH
            }
        }
    }

    init {
        launch {
            _languageFlow.value = getLanguage()
            _notificationsSettingsFlow.value = getNotificationsSettings()
        }
    }

    override suspend fun getNotificationsSettings(): NotificationsSettings {
        return withContext(Dispatchers.IO) {
            try {
                val settingsJson = settings.getString(NOTIFICATIONS_SETTINGS_KEY, "")
                if (settingsJson != null) {
                    Json.decodeFromString(settingsJson)
                } else {
                    NotificationsSettings()
                }
            } catch (e: Exception) {
                NotificationsSettings()
            }
        }
    }
    
    override suspend fun updateNotificationsSettings(settings: NotificationsSettings) {
        withContext(Dispatchers.IO) {
            val settingsJson = Json.encodeToString(settings)
            this@DefaultSettingsRepository.settings.putString(NOTIFICATIONS_SETTINGS_KEY, settingsJson)
            _notificationsSettingsFlow.value = settings
        }
    }
}
package settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsRepository {
    val notificationsSettingsFlow: Flow<NotificationsSettings>
    suspend fun updateNotificationsSettings(settings: NotificationsSettings)
}

class DefaultSettingsRepository : SettingsRepository {
    private val _notificationsSettings = MutableStateFlow(NotificationsSettings())
    override val notificationsSettingsFlow = _notificationsSettings.asStateFlow()

    override suspend fun updateNotificationsSettings(settings: NotificationsSettings) {
        _notificationsSettings.value = settings
    }
}
