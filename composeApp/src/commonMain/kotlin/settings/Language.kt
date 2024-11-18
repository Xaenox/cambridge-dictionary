package settings

enum class Language(val code: String, val region: String, val displayName: String) {
    ENGLISH("en", "US", "English"),
    SPANISH("es", "ES", "Español");

    companion object {
        fun fromCode(code: String): Language {
            return entries.find { it.code == code } ?: ENGLISH
        }
    }
}
