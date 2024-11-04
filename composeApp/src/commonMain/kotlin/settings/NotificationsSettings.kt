package settings

data class NotificationsSettings(
    val wordOfTheDay: Boolean = true,
    val newFeatures: Boolean = true,
    val weeklyDigest: Boolean = false
)
