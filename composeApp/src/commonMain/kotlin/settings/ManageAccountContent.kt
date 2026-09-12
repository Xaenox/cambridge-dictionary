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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

@Composable
fun ManageAccountContent(
    component: ManageAccountComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Quire.spacing.s4)
    ) {
        // Toolbar
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            QButton(
                onClick = { component.onBackClicked() },
                variant = QButtonVariant.Icon,
                leadingIcon = QIcons.Back,
                modifier = Modifier.align(Alignment.CenterStart),
                content = {},
            )
            Text(
                String(AppStrings.settings.manageAccount),
                modifier = Modifier.align(Alignment.Center),
                style = Quire.typography.titleM,
                color = Quire.colors.ink,
            )
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        // User Info
        state.account?.let { account ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                account.avatarURL?.let {
                    SubcomposeAsyncImage(
                        model = it,
                        contentDescription = String(AppStrings.accessibility.profilePicture),
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(Quire.spacing.s4))

                Text(
                    text = account.name,
                    style = Quire.typography.titleM,
                    color = Quire.colors.ink,
                )

                Text(
                    text = account.email,
                    style = Quire.typography.bodyL,
                    color = Quire.colors.inkSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Delete Account Button
        QButton(
            onClick = { component.onDeleteAccountClicked() },
            variant = QButtonVariant.Danger,
            enabled = !state.isLoading,
            loading = state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = String(AppStrings.settings.deleteAccount),
                style = Quire.typography.label,
            )
        }
    }
}
