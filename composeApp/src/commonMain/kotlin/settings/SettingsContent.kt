package settings

import dev.xaenox.uilib.components.icons.IconArrowRight
import androidx.compose.foundation.clickable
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
import dev.xaenox.uilib.components.listItemClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import catalog.QuireCatalogScreen
import coil3.compose.SubcomposeAsyncImage
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.DictionaryButton
import purchases.SubscriptionState
import localization.AppStrings
import localization.String
import localization.StringDesc
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.settings_language
import org.jetbrains.compose.resources.stringResource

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

//        Title("Subscription")
//        when (val subState = settingsState.subscriptionState) {
//            is SubscriptionState.Premium -> {
//                ItemWithInfo("Current plan", "Premium")
//                subState.expirationDate?.let { date ->
//                    ItemWithInfo("Expires", date)
//                }
//            }
//            is SubscriptionState.Free -> {
//                ItemWithInfo("Current plan", "Free")
//                ItemWithAction("Upgrade to premium") {
//                    component.onUpgradeToPremiumClicked()
//                }
//            }
//            SubscriptionState.Loading -> {
//                ItemWithInfo("Current plan", "Loading...")
//            }
//        }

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
//        ItemWithAction("Terms of service") {
//            component.onTermsOfServiceClicked()
//        }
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
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    String(AppStrings.settings.languageSelect),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                
                Language.values().forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .listItemClickable {
                                onLanguageSelected(language)
                                onDismissRequest()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            language.displayName,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (language == currentLanguage) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = String(AppStrings.settings.languageSelected),
                                tint = MaterialTheme.colorScheme.primary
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
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AccountContent(account: Account) {
    Column(
        Modifier.padding(vertical = 8.dp)
    ) {
//        account.avatarURL?.let {
//            SubcomposeAsyncImage(
//                modifier = Modifier.size(150.dp).clip(CircleShape).padding(bottom = 12.dp),
//                model = it,
//                contentDescription = null,
//            )
//        } // TODO: Add default avatar

        Text(
            account.name, style = MaterialTheme.typography.bodyMedium,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            account.email, style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
        )
    }
}

@Composable
fun Title(text: String) {
    Text(
        text,
        modifier = Modifier.padding(vertical = 6.dp),
        style = MaterialTheme.typography.bodyMedium,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun ItemWithInfo(text: String, info: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )

        Text(
            info,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )
    }
}

@Composable
fun ItemWithAction(text: String, onClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().listItemClickable(onClick = onClick).padding(vertical = 12.dp)
    ) {
        Text(
            text, style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )

        Icon(
            imageVector = IconArrowRight,
            contentDescription = "Arrow right"
        )
    }
}

@Composable
fun ItemWithAction(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().listItemClickable(onClick = onClick).padding(vertical = 12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title, style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
            )
            Text(
                subtitle, style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Icon(
            imageVector = IconArrowRight,
            contentDescription = "Arrow right"
        )
    }
}
