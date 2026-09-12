package auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.xaenox.uilib.components.QBottomSheet
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

@Composable
fun GoogleAuthFallbackBottomSheet(
    onOpenDeviceSettings: () -> Unit,
    onSwitchToEmailAuth: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    QBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        skipPartiallyExpanded = true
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
            .padding(Quire.spacing.s6),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Title
        Text(
            text = String(AppStrings.auth.googleFailedTitle),
            style = Quire.typography.titleM,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        // Subtitle
        Text(
            text = String(AppStrings.auth.googleNoAccount),
            style = Quire.typography.bodyL,
            color = Quire.colors.inkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        Text(
            text = String(AppStrings.auth.googleChooseContinue),
            style = Quire.typography.body,
            color = Quire.colors.inkMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        // Option 1: Add Google Account
        FallbackOptionCard(
            icon = QIcons.Settings,
            title = String(AppStrings.auth.googleAddAccount),
            description = String(AppStrings.auth.googleSettingsDesc),
            buttonText = String(AppStrings.auth.googleOpenSettings),
            onClick = onOpenDeviceSettings,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        // Option 2: Email Auth
        FallbackOptionCard(
            icon = QIcons.Mail,
            title = String(AppStrings.auth.switchEmailTitle),
            description = String(AppStrings.auth.switchEmailDesc),
            buttonText = String(AppStrings.auth.continueEmail),
            onClick = onSwitchToEmailAuth,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s6))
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
            .padding(Quire.spacing.s4)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = Quire.spacing.s2)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Quire.colors.accent,
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = Quire.spacing.s2)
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
            modifier = Modifier.padding(bottom = Quire.spacing.s4)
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
