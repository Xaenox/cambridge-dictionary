package settings

data class Settings(
    val account: Account?,
    val currentPlan: Plan,
    val language: String,
) {
    companion object {
        fun mock() = Settings(Account.mock(), Plan.Free, "English")
    }
}

data class Account(
    val name: String,
    val email: String,
    val avatarURL: String,
) {
    companion object {
        fun mock() = Account("Anton", "anton@anton.com", "www.")
    }
}

enum class Plan {
    Free,
    Pro,
}