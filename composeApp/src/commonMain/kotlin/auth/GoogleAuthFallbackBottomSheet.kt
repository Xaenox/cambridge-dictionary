package auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAuthFallbackBottomSheet(
    onOpenDeviceSettings: () -> Unit,
    onSwitchToEmailAuth: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberModalBottomSheetState(true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = Quire.colors.bg,
        sheetState = state
    ) {
        val scrollState = rememberScrollState()
        GoogleAuthFallbackContent(
            modifier = Modifier.verticalScroll(scrollState),
            onOpenDeviceSettings = onOpenDeviceSettings,
            onSwitchToEmailAuth = onSwitchToEmailAuth,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun GoogleAuthFallbackContent(
    onOpenDeviceSettings: () -> Unit,
    onSwitchToEmailAuth: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Title
        Text(
            text = String(AppStrings.auth.googleFailedTitle),
            style = Quire.typography.titleM,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = String(AppStrings.auth.googleNoAccount),
            style = Quire.typography.bodyL,
            color = Quire.colors.inkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = String(AppStrings.auth.googleChooseContinue),
            style = Quire.typography.body,
            color = Quire.colors.inkMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Option 1: Add Google Account
        FallbackOptionCard(
            icon = Icons.Default.Settings,
            title = String(AppStrings.auth.googleAddAccount),
            description = String(AppStrings.auth.googleSettingsDesc),
            buttonText = String(AppStrings.auth.googleOpenSettings),
            onClick = onOpenDeviceSettings,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Option 2: Email Auth
        FallbackOptionCard(
            icon = Icons.Default.Email,
            title = String(AppStrings.auth.switchEmailTitle),
            description = String(AppStrings.auth.switchEmailDesc),
            buttonText = String(AppStrings.auth.continueEmail),
            onClick = onSwitchToEmailAuth,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FallbackOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(Quire.shapes.lg)
            .background(Quire.colors.bg)
            .border(0.5.dp, Quire.colors.edge, Quire.shapes.lg)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Quire.colors.accent,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 8.dp)
            )

            Text(
                text = title,
                style = Quire.typography.titleS,
                color = Quire.colors.ink,
            )
        }

        Text(
            text = description,
            style = Quire.typography.body,
            color = Quire.colors.inkSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        QButton(
            onClick = onClick,
            variant = QButtonVariant.Primary,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = buttonText,
                style = Quire.typography.label,
            )
        }
    }
}
