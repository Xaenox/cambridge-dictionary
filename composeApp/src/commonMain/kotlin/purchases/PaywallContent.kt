package purchases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String


@Composable
fun PaywallContent(component: PaywallComponent) {
    val state by component.state.subscribeAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Quire.spacing.s4)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Quire.spacing.s6)
        ) {
            QButton(
                onClick = { component.onDismiss() },
                variant = QButtonVariant.Icon,
                leadingIcon = QIcons.Cross,
                modifier = Modifier.align(Alignment.TopEnd),
                content = {},
            )

            Text(
                String(AppStrings.purchases.upgradeTitle),
                modifier = Modifier.align(Alignment.Center),
                style = Quire.typography.titleM,
                color = Quire.colors.ink,
            )
        }

        // Features list
        val premiumFeatures = listOf(
            PremiumFeature(
                String(AppStrings.purchases.unlimitedSearchesTitle),
                String(AppStrings.purchases.unlimitedSearchesDesc),
                QIcons.Search
            ),
            PremiumFeature(
                String(AppStrings.purchases.audioPronunciationTitle),
                String(AppStrings.purchases.audioPronunciationDesc),
                QIcons.Speaker
            ),
            PremiumFeature(
                String(AppStrings.purchases.advancedDefinitionsTitle),
                String(AppStrings.purchases.advancedDefinitionsDesc),
                QIcons.Book
            ),
            PremiumFeature(
                String(AppStrings.purchases.customWordListsTitle),
                String(AppStrings.purchases.customWordListsDesc),
                QIcons.Folder
            ),
            PremiumFeature(
                String(AppStrings.purchases.offlineAccessTitle),
                String(AppStrings.purchases.offlineAccessDesc),
                QIcons.Sparkles
            ),
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)
        ) {
            item {
                QSectionDivider(label = String(AppStrings.purchases.premiumFeatures))
            }

            items(premiumFeatures) { feature ->
                FeatureItem(feature)
            }
        }

        // Packages
        if (state.error != null) {
            Text(
                state.error!!,
                style = Quire.typography.body,
                color = Quire.colors.danger,
                modifier = Modifier.padding(Quire.spacing.s4)
            )
        } else if (state.isLoading) {
            QLoadingIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2)
            ) {
                items(state.packages) { pkg ->
                    PackageItem(
                        packageInfo = pkg,
                        onClick = { component.onPackageSelected(pkg) }
                    )
                }
            }
        }

        // Restore purchases button
        QButton(
            onClick = { component.onRestorePurchases() },
            variant = QButtonVariant.Ghost,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = Quire.spacing.s4)
        ) {
            Text(String(AppStrings.purchases.restore), style = Quire.typography.label)
        }
    }
}

@Composable
private fun FeatureItem(feature: PremiumFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Quire.spacing.s2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            feature.icon,
            contentDescription = null,
            tint = Quire.colors.accent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(Quire.spacing.s4))
        Column {
            Text(
                feature.title,
                style = Quire.typography.titleS,
                color = Quire.colors.ink,
            )
            Text(
                feature.description,
                style = Quire.typography.body,
                color = Quire.colors.inkSecondary,
            )
        }
    }
}

@Composable
private fun PackageItem(
    packageInfo: com.revenuecat.purchases.kmp.models.Package,
    onClick: () -> Unit
) {
    QButton(
        onClick = onClick,
        variant = QButtonVariant.Secondary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                packageInfo.storeProduct.title,
                style = Quire.typography.titleS,
            )
            Text(
                packageInfo.storeProduct.price.formatted,
                style = Quire.typography.body,
            )
        }
    }
}

private data class PremiumFeature(
    val title: String,
    val description: String,
    val icon: ImageVector
)
