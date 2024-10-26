package settings

class SettingsRepository {

    suspend fun getCurrentPlan(): Plan = Plan.Free

    suspend fun getLanguage() = "English"

}