package settings

import com.russhwolf.settings.Settings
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
) : SettingsRepository {
    private val _languageFlow = MutableStateFlow(Language.ENGLISH)
    override val languageFlow = _languageFlow.asStateFlow()

    companion object {
        private const val LANGUAGE_KEY = "app_language"
    }

    override suspend fun setLanguage(language: Language) {
        settings.putString(LANGUAGE_KEY, language.code)
        _languageFlow.value = language
    }

    override suspend fun getLanguage(): Language {
        return try {
            val languageCode = settings.getString(LANGUAGE_KEY, Language.ENGLISH.code)
            Language.fromCode(languageCode)
        } catch (e: Exception) {
            Language.ENGLISH
        }
    }

    init {
        kotlinx.coroutines.MainScope().launch {
            _languageFlow.value = getLanguage()
        }
    }
}
