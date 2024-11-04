package settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsRepository {
    suspend fun setLanguage(language: Language)
    suspend fun getLanguage(): Language
    val languageFlow: Flow<Language>
    suspend fun getCurrentPlan(): Plan = Plan.Free
}

class DefaultSettingsRepository(
    private val settings: com.russhwolf.settings.Settings
) : SettingsRepository, CoroutineScope {
    private val job = SupervisorJob()
    override val coroutineContext = Dispatchers.Default + job
    
    private val _languageFlow = MutableStateFlow(Language.ENGLISH)
    override val languageFlow = _languageFlow.asStateFlow()

    companion object {
        private const val LANGUAGE_KEY = "app_language"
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
        scope.launch {
            _languageFlow.value = getLanguage()
        }
    }
}
