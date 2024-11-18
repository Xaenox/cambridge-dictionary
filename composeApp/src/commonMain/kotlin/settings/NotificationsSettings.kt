package settings

import kotlinx.serialization.Serializable

@Serializable
data class NotificationsSettings(
    val wordOfTheDay: Boolean = true,
    val newFeatures: Boolean = true,
    val weeklyDigest: Boolean = false
)
