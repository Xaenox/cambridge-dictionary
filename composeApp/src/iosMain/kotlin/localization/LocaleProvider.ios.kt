package localization

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Default
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import settings.Language
import settings.SettingsRepository

actual class LocaleProvider(
    private val settingsRepository: SettingsRepository
) {
    actual suspend fun getCurrentLocale(): Language {
        return try {
            val savedLanguage = settingsRepository.languageFlow.first()
            savedLanguage
        } catch (e: Exception) {
            getSystemLocale()
        }
    }

    actual suspend fun getAvailableLocales(): List<Language> {
        return Language.entries
    }

    actual fun setLocale(locale: Language) {
        // Save to preferences
        CoroutineScope(Default).launch {
            settingsRepository.setLanguage(locale)
        }

        // Note: iOS doesn't allow programmatic locale changes at runtime
        // User needs to change system language or restart the app
    }

    actual fun getSystemLocale(): Language {
        val currentLocale = NSLocale.currentLocale()
        val languageCode = currentLocale.languageCode

        return Language.fromCode(languageCode)
    }
}