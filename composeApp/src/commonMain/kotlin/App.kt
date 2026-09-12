import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import root.RootComponent
import root.RootScreen
import settings.Language
import settings.SettingsRepository
import utils.AppWithLocale
import utils.LocalLocalization

@Composable
@Preview
fun App(component: RootComponent) {
    val settingsRepository: SettingsRepository = koinInject<SettingsRepository>()
    val currentLanguage by settingsRepository.languageFlow.collectAsState(initial = Language.ENGLISH)
    // Root of the Quire design-system migration: every screen now resolves Quire.* tokens
    // (colors/typography/spacing/shapes/motion/haptics) and a Material theme derived from
    // them. Light-only for now (Navy); a dark Ink palette can be wired to a settings toggle
    // or isSystemInDarkTheme() once the screen migration completes.
    CompositionLocalProvider(LocalLocalization provides currentLanguage) {
        AppWithLocale {
            QuireTheme(palette = QuirePalette.Navy) {
                RootScreen(component = component)
            }
        }
    }
}
