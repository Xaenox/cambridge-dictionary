package settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import catalog.QuireCatalogScreen
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.DictionaryButton
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.components.QSettingsRow
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

@Composable
fun SettingsContent(component: SettingsComponent, modifier: Modifier = Modifier) {
    val settingsState = component.settings.subscribeAsState().value
    var showCatalog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
                .verticalScroll(
                    rememberScrollState(),
                )
        ) {

            Toolbar()

            settingsState.account?.let {
                AccountContent(account = it)
            }

            Title(String(AppStrings.settings.account))
            ItemWithAction(settingsState.account?.let { String(AppStrings.settings.manageAccount) } ?: String(AppStrings.settings.signIn) ) {
                component.onManageAccountClicked()
            }

            Title(String(AppStrings.settings.title))
            LanguageSelector(
                currentLanguage = settingsState.language,
                onLanguageSelected = { component.onLanguageChanged(it) },
                isBottomSheetVisible = component.isLanguageBottomSheetVisible.subscribeAsState().value,
                onSelectorClicked = { component.onLanguageSelectorClicked() },
                onDismissRequest = { component.onLanguageBottomSheetDismissed() }
            )
            ItemWithAction(String(AppStrings.settings.notifications)) {
                component.onNotificationClicked()
            }

            Title(String(AppStrings.settings.about))
            ItemWithAction(String(AppStrings.settings.privacyPolicy)) {
                component.onPrivacyPolicyClicked()
            }
            ItemWithAction(String(AppStrings.settings.helpCenter)) {
                component.onHelpCenterClicked()
            }

            Title("Developer")
            ItemWithAction(
                title = "Quire Catalog",
                subtitle = "Design system reference",
                onClick = { showCatalog = true },
            )

            settingsState.account?.let {
                DictionaryButton(String(AppStrings.settings.logOut)) { component.onLogoutClicked() }
            } ?: run {
                DictionaryButton(String(AppStrings.settings.signIn)) { component.onSignInClicked() }
            }
            Spacer(Modifier.height(32.dp))
        }

        if (showCatalog) {
            QuireCatalogScreen(
                modifier = Modifier.fillMaxSize(),
                onClose = { showCatalog = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelector(
    currentLanguage: Language,
    onLanguageSelected: (Language) -> Unit,
    isBottomSheetVisible: Boolean,
    onSelectorClicked: () -> Unit,
    onDismissRequest: () -> Unit
) {
    ItemWithAction(
        text = String(AppStrings.settings.language(currentLanguage.displayName)),
        onClick = onSelectorClicked
    )

    if (isBottomSheetVisible) {
        val sheetState = rememberModalBottomSheetState()

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = Quire.colors.bg,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    String(AppStrings.settings.languageSelect),
                    style = Quire.typography.titleM,
                    color = Quire.colors.ink,
                    modifier = Modifier.padding(16.dp)
                )

                Language.values().forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .qClickable(onClick = {
                                onLanguageSelected(language)
                                onDismissRequest()
                            })
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            language.displayName,
                            style = Quire.typography.bodyL,
                            color = Quire.colors.ink,
                        )
                        if (language == currentLanguage) {
                            Icon(
                                imageVector = QIcons.Check,
                                contentDescription = String(AppStrings.settings.languageSelected),
                                tint = Quire.colors.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                // Add some padding at the bottom to account for system navigation
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun Toolbar() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
    ) {
        Text(
            String(AppStrings.settings.title),
            Modifier.align(Alignment.Center),
            style = Quire.typography.titleS,
            color = Quire.colors.ink,
        )
    }
}

@Composable
fun AccountContent(account: Account) {
    Column(
        Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            account.name,
            style = Quire.typography.titleS,
            color = Quire.colors.ink,
        )
        Text(
            account.email,
            style = Quire.typography.body,
            color = Quire.colors.inkSecondary,
        )
    }
}

@Composable
fun Title(text: String) {
    QSectionDivider(
        label = text,
        modifier = Modifier.padding(vertical = 6.dp),
    )
}

@Composable
fun ItemWithInfo(text: String, info: String) {
    QSettingsRow(title = text, value = info)
}

@Composable
fun ItemWithAction(text: String, onClick: () -> Unit) {
    QSettingsRow(title = text, onClick = onClick)
}

@Composable
fun ItemWithAction(title: String, subtitle: String, onClick: () -> Unit) {
    QSettingsRow(title = title, subtitle = subtitle, onClick = onClick)
}
