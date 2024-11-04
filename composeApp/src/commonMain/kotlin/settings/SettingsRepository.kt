package settings

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SettingsRepository {
    suspend fun setLanguage(language: Language)
    suspend fun getLanguage(): Language
    val languageFlow: Flow<Language>
}

class DefaultSettingsRepository(
    private val settings: Settings
) : SettingsRepository {
    private val _languageFlow = MutableStateFlow(getLanguage())
    override val languageFlow = _languageFlow.asStateFlow()

    companion object {
        private const val LANGUAGE_KEY = "app_language"
    }

    override suspend fun setLanguage(language: Language) {
        settings.putString(LANGUAGE_KEY, language.code)
        _languageFlow.value = language
    }

    override suspend fun getLanguage(): Language {
        val languageCode = settings.getStringOrNull(LANGUAGE_KEY) ?: Language.ENGLISH.code
        return Language.fromCode(languageCode)
    }
}
