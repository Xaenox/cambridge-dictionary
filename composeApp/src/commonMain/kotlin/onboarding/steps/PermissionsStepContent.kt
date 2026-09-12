package onboarding.steps

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import notifications.PermissionState
import onboarding.PermissionItem
import org.jetbrains.compose.ui.tooling.preview.Preview
import localization.AppStrings
import localization.String
import localization.resolve

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview
fun PermissionsStepContent(
    component: PermissionsStepComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val permissions = component.permissions.subscribeAsState()
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(Quire.spacing.s6),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String(AppStrings.onboarding.permissionsTitle),
            style = Quire.typography.titleL,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = Quire.spacing.s4)
        )

        Text(
            text = String(AppStrings.onboarding.permissionsSubtitle),
            style = Quire.typography.bodyL,
            textAlign = TextAlign.Center,
            color = Quire.colors.inkSecondary,
            modifier = Modifier.padding(bottom = Quire.spacing.s7)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)
        ) {
            permissions.value.forEach { permission ->
                PermissionItem(
                    permission = permission,
                    onRequestPermission = { component.onPermissionRequested(permission) },
                    onOpenSettings = { component.onOpenSettingsClicked(permission) }
                )
            }
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s6))
    }
}

@Composable
private fun PermissionItem(
    permission: PermissionItem,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.lg)
            .background(Quire.colors.bg)
            .border(0.5.dp, Quire.colors.edge, Quire.shapes.lg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Quire.spacing.s4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = permission.emoji, // Emoji part
                    style = Quire.typography.titleL,
                    modifier = Modifier.padding(end = Quire.spacing.s2)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = permission.title.resolve(), // Text without emoji and space
                        style = Quire.typography.titleS,
                        color = Quire.colors.ink,
                    )

                    Text(
                        text = permission.description.resolve(),
                        style = Quire.typography.body,
                        color = Quire.colors.inkSecondary,
                        modifier = Modifier.padding(top = Quire.spacing.s1, bottom = Quire.spacing.s2)
                    )

                    when {
                        permission.isGranted -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = QIcons.Check,
                                    contentDescription = null,
                                    tint = Quire.colors.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String(AppStrings.onboarding.permissionAllowed),
                                    style = Quire.typography.label,
                                    color = Quire.colors.accent,
                                    modifier = Modifier.padding(start = Quire.spacing.s1)
                                )
                            }
                        }
                        permission.permissionState == PermissionState.DeniedPermanently -> {
                            Column {
                                Text(
                                    text = String(AppStrings.onboarding.permissionDenied),
                                    style = Quire.typography.label,
                                    color = Quire.colors.danger,
                                    modifier = Modifier.padding(bottom = Quire.spacing.s1)
                                )
                                QButton(
                                    onClick = onOpenSettings,
                                    variant = QButtonVariant.Secondary,
                                ) {
                                    Text(
                                        text = String(AppStrings.onboarding.permissionOpenSettings),
                                        style = Quire.typography.label
                                    )
                                }
                            }
                        }
                        // TODO: Handle PermissionState.ShouldExplain separately — show explanation UI before requesting permission
                        else -> {
                            QButton(
                                onClick = onRequestPermission,
                                variant = QButtonVariant.Primary,
                            ) {
                                Text(
                                    text = String(AppStrings.onboarding.permissionAllow),
                                    style = Quire.typography.label
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
