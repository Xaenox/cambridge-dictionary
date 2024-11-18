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
import components.icons.IconCross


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
                Icon(IconCross, contentDescription = "Close")
            }
            
            Text(
                "Upgrade to Premium",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Features list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Premium Features",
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
            Text("Restore Purchases")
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

private val premiumFeatures = listOf(
    PremiumFeature(
        "Unlimited Searches",
        "Search for any word without daily limits",
        Icons.Default.Search
    ),
    PremiumFeature(
        "Audio Pronunciation",
        "Listen to native pronunciations for all words",
        Icons.Default.PlayArrow
    ),
    PremiumFeature(
        "Advanced Definitions",
        "Access complete definitions, etymology, and usage examples",
        Icons.Default.MailOutline
    ),
    PremiumFeature(
        "Custom Word Lists",
        "Create and organize multiple word lists",
        Icons.Default.List
    ),
    PremiumFeature(
        "Offline Access",
        "Access your saved words and definitions without internet",
        Icons.Default.ArrowDropDown
    ),
//    PremiumFeature(
//        "No Ads",
//        "Enjoy an ad-free experience",
//        Icons.Default.Block
//    )
)
