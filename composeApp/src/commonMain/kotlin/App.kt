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
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import utils.Strings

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
            LanguageTest()
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun LanguageTest() {
    val currentLanguage = LocalLanguage.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Strings.welcomeMessage),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(Strings.searchHint),
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Current Language: ${currentLanguage.name}")
    }
}
