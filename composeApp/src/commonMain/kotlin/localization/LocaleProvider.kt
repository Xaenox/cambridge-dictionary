package localization

import settings.Language

/**
 * Platform-specific locale provider for managing app language settings
 */
expect class LocaleProvider {
    /**
     * Get the current app locale
     */
    suspend fun getCurrentLocale(): Language

    /**
     * Get list of available locales supported by the app
     */
    suspend fun getAvailableLocales(): List<Language>

    /**
     * Set the app locale
     */
    fun setLocale(locale: Language)

    /**
     * Get the system default locale
     */
    fun getSystemLocale(): Language
}