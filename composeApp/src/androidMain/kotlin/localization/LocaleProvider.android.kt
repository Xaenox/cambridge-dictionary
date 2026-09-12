package localization

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import settings.Language
import settings.SettingsRepository

actual class LocaleProvider(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val job = SupervisorJob()
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + job)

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
        coroutineScope.launch {
            settingsRepository.setLanguage(locale)
        }

        // Apply to app
        val localeList = LocaleListCompat.forLanguageTags("${locale.code}-${locale.region}")
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    actual fun getSystemLocale(): Language {
        val systemLocale = context.resources.configuration.locales[0]

        return Language.fromCode(systemLocale.language)
    }
}