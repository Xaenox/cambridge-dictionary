package settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import utils.Logger
import utils.safeLaunch

interface SettingsRepository {
    suspend fun setLanguage(language: Language)
    suspend fun getLanguage(): Language
    val languageFlow: Flow<Language>
    suspend fun getCurrentPlan(): Plan = Plan.Free

    suspend fun getNotificationsSettings(): NotificationsSettings
    suspend fun updateNotificationsSettings(settings: NotificationsSettings)
    val notificationsSettingsFlow: Flow<NotificationsSettings>

    suspend fun isOnboardingCompleted(): Boolean
    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun hasCompletedFirstSearch(): Boolean
    suspend fun setFirstSearchCompleted(completed: Boolean)

    // Install time tracking for analytics
    suspend fun getInstallTime(): Long
    suspend fun setInstallTime(time: Long)

    // First search tracking for analytics
    suspend fun getFirstSearchTime(): Long
    suspend fun setFirstSearchTime(time: Long)
    suspend fun getFirstSearchSource(): String?
    suspend fun setFirstSearchSource(source: String)
}

class DefaultSettingsRepository(
    private val settings: Settings
) : SettingsRepository {
    private val job = SupervisorJob()
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + job)

    private val _languageFlow = MutableStateFlow(Language.ENGLISH)
    override val languageFlow = _languageFlow.asStateFlow()

    private val _notificationsSettingsFlow = MutableStateFlow(NotificationsSettings())
    override val notificationsSettingsFlow = _notificationsSettingsFlow.asStateFlow()

    companion object {
        private const val LANGUAGE_KEY = "app_language"
        private const val NOTIFICATIONS_SETTINGS_KEY = "notifications_settings"
        private const val ONBOARDING_COMPLETED_KEY = "onboarding_completed"
        private const val FIRST_SEARCH_COMPLETED_KEY = "first_search_completed"
        private const val INSTALL_TIME_KEY = "install_time"
        private const val FIRST_SEARCH_TIME_KEY = "first_search_time"
        private const val FIRST_SEARCH_SOURCE_KEY = "first_search_source"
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
                Logger.w("Can't get language from settings, using default", throwable = e)
                Language.ENGLISH
            }
        }
    }

    init {
        coroutineScope.safeLaunch {
            _languageFlow.value = getLanguage()
            _notificationsSettingsFlow.value = getNotificationsSettings()
        }
    }

    override suspend fun getNotificationsSettings(): NotificationsSettings {
        return withContext(Dispatchers.IO) {
            try {
                val settingsJson = settings.getString(NOTIFICATIONS_SETTINGS_KEY, "")
                if (settingsJson.isNotEmpty()) {
                    Json.decodeFromString(settingsJson)
                } else {
                    NotificationsSettings()
                }
            } catch (e: Exception) {
                Logger.w("Can't get notifications settings from settings, using default", throwable = e)
                NotificationsSettings()
            }
        }
    }

    override suspend fun updateNotificationsSettings(settings: NotificationsSettings) {
        withContext(Dispatchers.IO) {
            val settingsJson = Json.encodeToString(settings)
            this@DefaultSettingsRepository.settings.putString(
                NOTIFICATIONS_SETTINGS_KEY,
                settingsJson
            )
            _notificationsSettingsFlow.value = settings
        }
    }

    override suspend fun isOnboardingCompleted(): Boolean {
        return withContext(Dispatchers.IO) {
            settings.getBoolean(ONBOARDING_COMPLETED_KEY, false)
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        withContext(Dispatchers.IO) {
            settings.putBoolean(ONBOARDING_COMPLETED_KEY, completed)
        }
    }

    override suspend fun hasCompletedFirstSearch(): Boolean {
        return withContext(Dispatchers.IO) {
            settings.getBoolean(FIRST_SEARCH_COMPLETED_KEY, false)
        }
    }

    override suspend fun setFirstSearchCompleted(completed: Boolean) {
        withContext(Dispatchers.IO) {
            settings.putBoolean(FIRST_SEARCH_COMPLETED_KEY, completed)
        }
    }

    override suspend fun getInstallTime(): Long {
        return withContext(Dispatchers.IO) {
            settings.getLong(INSTALL_TIME_KEY, 0L)
        }
    }

    override suspend fun setInstallTime(time: Long) {
        withContext(Dispatchers.IO) {
            settings.putLong(INSTALL_TIME_KEY, time)
        }
    }

    override suspend fun getFirstSearchTime(): Long {
        return withContext(Dispatchers.IO) {
            settings.getLong(FIRST_SEARCH_TIME_KEY, 0L)
        }
    }

    override suspend fun setFirstSearchTime(time: Long) {
        withContext(Dispatchers.IO) {
            settings.putLong(FIRST_SEARCH_TIME_KEY, time)
        }
    }

    override suspend fun getFirstSearchSource(): String? {
        return withContext(Dispatchers.IO) {
            val source = settings.getString(FIRST_SEARCH_SOURCE_KEY, "")
            source.ifEmpty { null }
        }
    }

    override suspend fun setFirstSearchSource(source: String) {
        withContext(Dispatchers.IO) {
            settings.putString(FIRST_SEARCH_SOURCE_KEY, source)
        }
    }
}
