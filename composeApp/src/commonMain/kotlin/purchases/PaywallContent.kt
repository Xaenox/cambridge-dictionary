package purchases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.DictionaryButton
import dev.xaenox.uilib.components.icons.IconCross
import localization.AppStrings
import localization.String


@Composable
fun PaywallContent(component: PaywallComponent) {
    val state by component.state.subscribeAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            IconButton(
                onClick = { component.onDismiss() },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(IconCross, contentDescription = String(AppStrings.accessibility.close))
            }
            
            Text(
                String(AppStrings.purchases.upgradeTitle),
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Features list
        val premiumFeatures = listOf(
                PremiumFeature(
                    String(AppStrings.purchases.unlimitedSearchesTitle),
                    String(AppStrings.purchases.unlimitedSearchesDesc),
                    Icons.Default.Search
                ),
                PremiumFeature(
                    String(AppStrings.purchases.audioPronunciationTitle),
                    String(AppStrings.purchases.audioPronunciationDesc),
                    Icons.Default.PlayArrow
                ),
                PremiumFeature(
                    String(AppStrings.purchases.advancedDefinitionsTitle),
                    String(AppStrings.purchases.advancedDefinitionsDesc),
                    Icons.Default.MailOutline
                ),
                PremiumFeature(
                    String(AppStrings.purchases.customWordListsTitle),
                    String(AppStrings.purchases.customWordListsDesc),
                    Icons.Default.List
                ),
                PremiumFeature(
                    String(AppStrings.purchases.offlineAccessTitle),
                    String(AppStrings.purchases.offlineAccessDesc),
                    Icons.Default.ArrowDropDown
                ),
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    String(AppStrings.purchases.premiumFeatures),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(premiumFeatures) { feature ->
                FeatureItem(feature)
            }
        }

        // Packages
        if (state.error != null) {
            Text(
                state.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        } else if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
        TextButton(
            onClick = { component.onRestorePurchases() },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 16.dp)
        ) {
            Text(String(AppStrings.purchases.restore))
        }
    }
}

@Composable
private fun FeatureItem(feature: PremiumFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            feature.icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                feature.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                feature.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun PackageItem(
    packageInfo: com.revenuecat.purchases.kmp.models.Package,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                packageInfo.storeProduct.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                packageInfo.storeProduct.price.formatted,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private data class PremiumFeature(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

