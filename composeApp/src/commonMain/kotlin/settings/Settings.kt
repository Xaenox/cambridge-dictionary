package settings

import purchases.SubscriptionState

data class Settings(
    val account: Account?,
    val currentPlan: Plan,
    val language: Language = Language.ENGLISH,
    val subscriptionState: SubscriptionState = SubscriptionState.Free
) {
    companion object {
        fun mock() = Settings(Account.mock(), Plan.Free, Language.ENGLISH)
    }
}

data class Account(
    val name: String,
    val email: String,
    val avatarURL: String?,
) {
    companion object {
        // FIXME: Important to remove it later!
        fun mock() = Account(
            "Anton",
            "anton@anton.com",
            "https://brickmypicture.com/themes/custom/bricktheme/img/homepage/hero-example-1.png"
        )
    }
}

enum class Plan {
    Free,
    Pro,
}
