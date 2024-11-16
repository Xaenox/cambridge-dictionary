import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import settings.Language
import org.koin.compose.koinInject
import settings.SettingsRepository
import org.jetbrains.compose.ui.tooling.preview.Preview
import root.RootComponent
import root.RootScreen
import utils.NewsreaderTypography

val LocalLanguage = compositionLocalOf { Language.ENGLISH }

@Composable
@Preview
fun App(component: RootComponent) {
    val settingsRepository = koinInject<SettingsRepository>()
    val currentLanguage by settingsRepository.languageFlow.collectAsState(initial = Language.ENGLISH)
    
    // Set up app-wide language configuration
    // Note: Platform-specific locale handling should be implemented
    // in androidMain and iosMain source sets
    
    MaterialTheme(
        typography = NewsreaderTypography()
    ) {
        CompositionLocalProvider(LocalLanguage provides currentLanguage) {
            RootScreen(component = component)
        }
    }
}
