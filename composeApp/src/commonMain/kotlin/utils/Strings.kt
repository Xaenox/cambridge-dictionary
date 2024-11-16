package utils

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

@OptIn(ExperimentalResourceApi::class)
object Strings {
    val appName = StringResource("app_name")
    val welcomeMessage = StringResource("welcome_message")
    val searchHint = StringResource("search_hint")
    val settings = StringResource("settings")
    val language = StringResource("language")
}
