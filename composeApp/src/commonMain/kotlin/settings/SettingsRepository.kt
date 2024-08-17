package settings

class SettingsRepository {

    suspend fun getAccount(): Account = Account.mock()

    suspend fun getCurrentPlan(): Plan = Plan.Free

    suspend fun getLanguage() = "English"

    suspend fun singIn(): Account {
        return Account.mock()
    }

    suspend fun logOut(): Boolean {
        return true
    }

}