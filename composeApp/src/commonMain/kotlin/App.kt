import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import root.RootComponent
import root.RootScreen
import settings.Language
import settings.SettingsRepository
import utils.AppWithLocale
import utils.LocalLocalization
import utils.NewsreaderTypography

@Composable
@Preview
fun App(component: RootComponent) {
    val settingsRepository: SettingsRepository = koinInject<SettingsRepository>()
    val currentLanguage by settingsRepository.languageFlow.collectAsState(initial = Language.ENGLISH)
    CompositionLocalProvider(LocalLocalization provides currentLanguage) {
        AppWithLocale {
            MaterialTheme(typography = NewsreaderTypography()) {
                RootScreen(component = component)
            }
        }
    }
}
