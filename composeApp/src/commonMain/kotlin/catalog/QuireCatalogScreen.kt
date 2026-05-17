package catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.icons.IconBack
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme

@Composable
fun QuireCatalogScreen(modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    var palette by rememberSaveable { mutableStateOf(QuirePalette.Navy) }

    QuireTheme(palette) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Quire.colors.bg),
        ) {
            if (onClose != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Quire.colors.bg)
                        .padding(Quire.spacing.s3),
                ) {
                    QButton(
                        onClick = onClose,
                        variant = QButtonVariant.Icon,
                        leadingIcon = IconBack,
                        content = {},
                    )
                }
            }

            CatalogPaletteSwitch(
                selected = palette,
                onSelect = { palette = it },
            )

            var tab by rememberSaveable { mutableStateOf(0) }
            TabRow(selectedTabIndex = tab) {
                listOf("Foundations", "Components", "Patterns").forEachIndexed { i, label ->
                    Tab(
                        selected = tab == i,
                        onClick = { tab = i },
                        text = { Text(label) },
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(Quire.spacing.s5),
            ) {
                when (tab) {
                    0 -> CatalogFoundationsTab()
                    1 -> CatalogComponentsTab()
                    2 -> CatalogPatternsTab()
                }
            }
        }
    }
}

@Composable internal fun CatalogFoundationsTab() = CatalogFoundationsTabContent()
@Composable internal fun CatalogComponentsTab() = CatalogComponentsTabContent()
@Composable internal fun CatalogPatternsTab() = CatalogPatternsTabContent()
