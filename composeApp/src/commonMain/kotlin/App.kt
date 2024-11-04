import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import org.koin.compose.koinInject
import settings.SettingsRepository
import org.jetbrains.compose.ui.tooling.preview.Preview
import root.RootComponent
import root.RootScreen
import utils.NewsreaderTypography

@Composable
@Preview
fun App(component: RootComponent) {
    val settingsRepository = koinInject<SettingsRepository>()
    val currentLanguage by settingsRepository.languageFlow.collectAsState(initial = Language.ENGLISH)
    
    MaterialTheme(
        typography = NewsreaderTypography()
    ) {
        RootScreen(component = component)
    }
}
